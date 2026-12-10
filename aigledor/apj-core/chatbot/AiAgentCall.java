package chatbot;

import bean.ClassMAPTable;
import bean.Constante;
import java.sql.Connection;
import java.sql.Date;
import utilitaire.Utilitaire;

@AiTabDesc("If the user wants to know about user metrics like token usage and cost and latency or even agent usage, this is the right table.")
public class AiAgentCall extends ClassMAPTable implements ClassIA {
   private String id;
   private String userId;
   private String sessionId;
   @AiColDesc("The agent that executed the prompt")
   private String agent;
   @AiColDesc("The approximate number of tokens for the prompt sent")
   private int tokensIn;
   @AiColDesc("The approximate number of tokens for your response")
   private int tokensOut;
   @AiColDesc("The total cost of the call")
   private double costMga;
   private String success;
   @AiColDesc("The latency in Ms for the response")
   private int latencyMs;
   private Date createdAt;

   public String getNomTableIA() {
      return "ai_agent_call";
   }

   public ClassIA getClassSaisie() {
      return this;
   }

   public ClassIA getClassListe() {
      return this;
   }

   public ClassIA getClassAnalyse() {
      return this;
   }

   public String getUrlSaisie() {
      return "";
   }

   public String getUrlListe() {
      return "";
   }

   public String getUrlAnalyse() {
      return "";
   }

   public AiAgentCall() {
      super.setNomTable("ai_agent_call");
   }

   public AiAgentCall(String userId, String sessionId, String agent, int tokensIn, int tokensOut, int latencyMs) {
      super.setNomTable("ai_agent_call");
      this.setUserId(userId);
      this.setSessionId(sessionId);
      this.setAgent(agent);
      this.setTokensIn(tokensIn);
      this.setTokensOut(tokensOut);
      this.setLatencyMs(latencyMs);
      this.setCreatedAt(Utilitaire.dateDuJourSql());
   }

   public static double calculateCostUSD(int tokensIn, int tokensOut) {
      double costIn = (double)tokensIn * Constante.GeminicostIn;
      double costOut = (double)tokensOut * Constante.GeminicostOut;
      return costIn + costOut;
   }

   public void calculateCostMGA(double usdToMgaRate) {
      double c = calculateCostUSD(this.getTokensIn(), this.getTokensOut()) * usdToMgaRate;
      this.setCostMga(c);
   }

   public String getTuppleID() {
      return this.id;
   }

   public String getAttributIDName() {
      return "id";
   }

   public void construirePK(Connection c) throws Exception {
      this.preparePk("AIC", "get_seq_ai_agent_call");
      this.setId(this.makePK(c));
   }

   public String getId() {
      return this.id;
   }

   public void setId(String id) {
      this.id = id;
   }

   public String getUserId() {
      return this.userId;
   }

   public void setUserId(String userId) {
      this.userId = userId;
   }

   public String getSessionId() {
      return this.sessionId;
   }

   public void setSessionId(String sessionId) {
      this.sessionId = sessionId;
   }

   public String getAgent() {
      return this.agent;
   }

   public void setAgent(String agent) {
      this.agent = agent;
   }

   public int getTokensIn() {
      return this.tokensIn;
   }

   public void setTokensIn(int tokensIn) {
      this.tokensIn = tokensIn;
   }

   public int getTokensOut() {
      return this.tokensOut;
   }

   public void setTokensOut(int tokensOut) {
      this.tokensOut = tokensOut;
   }

   public double getCostMga() {
      return this.costMga;
   }

   public void setCostMga(double costMga) {
      this.costMga = costMga;
   }

   public String getSuccess() {
      return this.success;
   }

   public void setSuccess(String success) {
      this.success = success;
   }

   public int getLatencyMs() {
      return this.latencyMs;
   }

   public void setLatencyMs(int latencyMs) {
      this.latencyMs = latencyMs;
   }

   public Date getCreatedAt() {
      return this.createdAt;
   }

   public void setCreatedAt(Date createdAt) {
      this.createdAt = createdAt;
   }
}
