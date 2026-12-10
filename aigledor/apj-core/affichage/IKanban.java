package affichage;

import java.sql.Connection;

public interface IKanban {
   String getKanbanCardDataContent(Connection var1) throws Exception;

   String getConditionDateFilter(String var1, String var2) throws Exception;
}
