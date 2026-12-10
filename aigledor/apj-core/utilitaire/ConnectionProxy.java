package utilitaire;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionProxy {
   private static final Set<Connection> openConnections = Collections.synchronizedSet(new HashSet());
   private static final Map<Connection, Long> creationTime = new ConcurrentHashMap();
   private static final Map<Connection, Exception> creationStackTraces = new ConcurrentHashMap();
   private static final long MAX_OPEN_TIME_MS = 60000L;

   private static boolean isReallyClosed(Connection conn) {
      try {
         return conn.isClosed();
      } catch (SQLException var2) {
         return true;
      }
   }

   private static void removeConnection(Connection conn) {
      openConnections.remove(conn);
      creationTime.remove(conn);
      creationStackTraces.remove(conn);
   }

   private static void purgeClosedConnections() {
      synchronized(openConnections) {
         Iterator<Connection> iterator = openConnections.iterator();

         while(iterator.hasNext()) {
            Connection connection = (Connection)iterator.next();
            if (isReallyClosed(connection)) {
               iterator.remove();
               creationTime.remove(connection);
               creationStackTraces.remove(connection);
            }
         }

      }
   }

   public static int getOpenConnectionCount() {
      purgeClosedConnections();
      return openConnections.size();
   }

   public static void printOpenConnections() {
      purgeClosedConnections();
      System.out.println("Connexions ouvertes : " + getOpenConnectionCount());
      synchronized(openConnections) {
         for(Connection connection : openConnections) {
            Exception creationStack = (Exception)creationStackTraces.get(connection);
            System.out.println(" - " + getOpeningLocation(creationStack));
         }

      }
   }

   public static int closeAllOpenConnections() {
      purgeClosedConnections();
      List<Connection> connectionsToClose;
      synchronized(openConnections) {
         connectionsToClose = new ArrayList(openConnections);
      }

      int closedCount = 0;

      for(Connection connection : connectionsToClose) {
         try {
            if (!isReallyClosed(connection)) {
               connection.close();
               ++closedCount;
            }
         } catch (Exception e) {
            System.err.println("Erreur fermeture connexion : " + e.getMessage());
            e.printStackTrace();
         }
      }

      purgeClosedConnections();
      return closedCount;
   }

   public static Connection wrap(final Connection realConnection) {
      purgeClosedConnections();
      if (!openConnections.isEmpty()) {
         synchronized(openConnections) {
            for(Connection c : openConnections) {
               if (!isReallyClosed(c)) {
                  System.err.println("Connexion dÃ©jÃ  ouverte avant d'en ouvrir une autre !");
                  Exception creationStack = (Exception)creationStackTraces.get(c);
                  if (creationStack != null) {
                     System.err.println("Ouverture depuis : " + getOpeningLocation(creationStack));
                  }
               }
            }
         }
      }

      Exception creationStack = new Exception("CrÃ©Ã©e ici");
      Connection proxyConn = (Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class[]{Connection.class}, new InvocationHandler() {
         private boolean closed = false;

         public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String methodName = method.getName();
            if (methodName.equals("close")) {
               if (!this.closed) {
                  realConnection.close();
                  this.closed = true;
                  ConnectionProxy.removeConnection((Connection)proxy);
                  System.out.println("Fermeture de la connexion");
               } else {
                  System.out.println("Connexion dÃ©jÃ  fermÃ©e");
               }

               return null;
            } else {
               return methodName.equals("isClosed") ? this.closed : method.invoke(realConnection, args);
            }
         }
      });
      openConnections.add(proxyConn);
      creationTime.put(proxyConn, System.currentTimeMillis());
      creationStackTraces.put(proxyConn, creationStack);
      System.out.println("Ouverture de la connexion depuis : " + getOpeningLocation(creationStack));
      return proxyConn;
   }

   private static String getOpeningLocation(Exception creationStack) {
      if (creationStack == null) {
         return "Lieu d'ouverture inconnu";
      } else {
         for(StackTraceElement element : creationStack.getStackTrace()) {
            String className = element.getClassName();
            if (!className.startsWith("java.lang.reflect.") && !className.startsWith("sun.reflect.") && !className.startsWith("utilitaire.ConnectionProxy") && !className.toLowerCase().contains("utildb") && !className.toLowerCase().contains("cgenutil")) {
               return element.getClassName() + "." + element.getMethodName() + "(" + element.getFileName() + ":" + element.getLineNumber() + ")";
            }
         }

         return "Lieu d'ouverture inconnu";
      }
   }
}
