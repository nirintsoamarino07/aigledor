package chatbot.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AntRunner {
   private final String antExecutable;
   private static final Logger logger = Logger.getLogger(AntRunner.class.getName());

   public AntRunner(String antExecutable) {
      this.antExecutable = antExecutable;
   }

   public int runAnt(String projectDir, String target, String buildFile) {
      int exitCode = -1;

      try {
         ProcessBuilder pb;
         if (buildFile != null && !buildFile.isEmpty()) {
            if (target != null && !target.isEmpty()) {
               pb = new ProcessBuilder(new String[]{this.antExecutable, "-f", buildFile, target});
            } else {
               pb = new ProcessBuilder(new String[]{this.antExecutable, "-f", buildFile});
            }
         } else if (target != null && !target.isEmpty()) {
            pb = new ProcessBuilder(new String[]{this.antExecutable, target});
         } else {
            pb = new ProcessBuilder(new String[]{this.antExecutable});
         }

         pb.directory(new File(projectDir));
         pb.redirectErrorStream(true);
         logger.info("Running: " + String.join(" ", pb.command()) + " in " + projectDir);
         Process process = pb.start();
         BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
         Throwable var8 = null;

         try {
            String line;
            try {
               while((line = reader.readLine()) != null) {
                  logger.fine("[ANT] " + line);
               }
            } catch (Throwable var19) {
               var8 = var19;
               throw var19;
            }
         } finally {
            if (reader != null) {
               if (var8 != null) {
                  try {
                     reader.close();
                  } catch (Throwable var18) {
                     var8.addSuppressed(var18);
                  }
               } else {
                  reader.close();
               }
            }

         }

         exitCode = process.waitFor();
         logger.info("Ant finished with exit code: " + exitCode);
      } catch (IOException e) {
         logger.log(Level.SEVERE, "Ant execution failed", e);
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         logger.log(Level.SEVERE, "Ant execution interrupted", e);
      }

      return exitCode;
   }
}
