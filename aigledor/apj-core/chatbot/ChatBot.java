package chatbot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.json.JSONException;
import org.json.JSONObject;

public class ChatBot {
   private String value;
   private String url;

   public ChatBot(String value, String url) {
      this.setValue(value);
      this.setUrl(url);
   }

   public String getValue() {
      return this.value;
   }

   public void setValue(String value) {
      this.value = value;
   }

   public String getUrl() {
      return this.url;
   }

   public void setUrl(String url) {
      this.url = url;
   }

   private static String extractRelevantResponseChatGPT(String jsonResponse) {
      int index = jsonResponse.indexOf("\"content\":");
      if (index != -1) {
         int start = jsonResponse.indexOf("\"", index + 10) + 1;
         int end = jsonResponse.indexOf("\"", start);
         return jsonResponse.substring(start, end);
      } else {
         return jsonResponse;
      }
   }

   public static String removeAllDoubleQuotes(String json) {
      return json.replace("\"", "");
   }

   public static void triggerSessionEndpoint(String apiUrl) throws IOException {
      String urlStr = apiUrl + "/apps/asyncAgent/users/u_123/sessions/s_123";
      URL url = new URL(urlStr);
      HttpURLConnection conn = (HttpURLConnection)url.openConnection();
      conn.setRequestMethod("POST");
      conn.setRequestProperty("Content-Type", "application/json");
      conn.setDoOutput(false);
      int responseCode = conn.getResponseCode();
      System.out.println("POST request sent. Response code: " + responseCode);
      conn.disconnect();
   }

   public static void sendMessage(String apiUrl, String message, String phone) throws IOException, JSONException {
      URL url = new URL(apiUrl);
      System.out.println("eto 1 " + apiUrl);
      HttpURLConnection conn = (HttpURLConnection)url.openConnection();
      System.out.println("eto 2 " + apiUrl);
      conn.setRequestMethod("POST");
      conn.setRequestProperty("Content-Type", "application/json");
      conn.setDoOutput(true);
      JSONObject json = new JSONObject();
      json.put("message", message);
      json.put("phone", phone);
      String jsonBody = json.toString();
      System.out.println("eto 3 " + apiUrl);
      OutputStream os = conn.getOutputStream();
      Throwable var8 = null;

      try {
         byte[] input = jsonBody.getBytes("utf-8");
         os.write(input, 0, input.length);
      } catch (Throwable var17) {
         var8 = var17;
         throw var17;
      } finally {
         if (os != null) {
            if (var8 != null) {
               try {
                  os.close();
               } catch (Throwable var16) {
                  var8.addSuppressed(var16);
               }
            } else {
               os.close();
            }
         }

      }

      System.out.println("eto 4 " + apiUrl);
      int responseCode = conn.getResponseCode();
      System.out.println("POST request sent. Response code: " + responseCode);
      BufferedReader br;
      if (responseCode >= 200 && responseCode < 300) {
         br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
      } else {
         br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "utf-8"));
      }

      StringBuilder response = new StringBuilder();

      String responseLine;
      while((responseLine = br.readLine()) != null) {
         response.append(responseLine.trim());
      }

      System.out.println("Response: " + response.toString());
      conn.disconnect();
   }

   public static String sendMessageWithFile(String prompt, File file, String apiUrl) throws Exception {
      String base64Data = encodeFileToBase64(file);
      String requestBody = String.format("{\n  \"app_name\": \"asyncAgent\",\n  \"user_id\": \"u_123\",\n  \"session_id\": \"s_123\",\n  \"new_message\": {\n    \"role\": \"user\",\n    \"parts\": [\n      {\"text\": \"%s\"},\n      {\n        \"inline_data\": {\n          \"mime_type\": \"image/png\",\n          \"data\": \"%s\"\n        }\n      }\n    ]\n  }\n}", escapeJson(prompt), base64Data);
      URL url = new URL(apiUrl);
      HttpURLConnection connection = (HttpURLConnection)url.openConnection();
      connection.setRequestMethod("POST");
      connection.setRequestProperty("Content-Type", "application/json");
      connection.setDoOutput(true);
      OutputStream os = connection.getOutputStream();
      Throwable var8 = null;

      try {
         byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
         os.write(input, 0, input.length);
      } catch (Throwable var46) {
         var8 = var46;
         throw var46;
      } finally {
         if (os != null) {
            if (var8 != null) {
               try {
                  os.close();
               } catch (Throwable var45) {
                  var8.addSuppressed(var45);
               }
            } else {
               os.close();
            }
         }

      }

      int responseCode = connection.getResponseCode();
      System.out.println("Response Code: " + responseCode);

      String var13;
      try {
         BufferedReader br = new BufferedReader(new InputStreamReader(responseCode >= 200 && responseCode < 300 ? connection.getInputStream() : connection.getErrorStream(), StandardCharsets.UTF_8));
         Throwable var53 = null;

         try {
            StringBuilder response = new StringBuilder();

            String responseLine;
            while((responseLine = br.readLine()) != null) {
               response.append(responseLine.trim());
            }

            String jsonResponse = response.toString();
            System.out.println("Raw Response: " + jsonResponse);
            var13 = jsonResponse;
         } catch (Throwable var48) {
            var53 = var48;
            throw var48;
         } finally {
            if (br != null) {
               if (var53 != null) {
                  try {
                     br.close();
                  } catch (Throwable var44) {
                     var53.addSuppressed(var44);
                  }
               } else {
                  br.close();
               }
            }

         }
      } finally {
         connection.disconnect();
      }

      return var13;
   }

   private static String encodeFileToBase64(File file) throws IOException {
      ByteArrayOutputStream buffer = new ByteArrayOutputStream();
      InputStream is = new FileInputStream(file);
      Throwable var3 = null;

      try {
         byte[] data = new byte[8192];

         int nRead;
         while((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
         }
      } catch (Throwable var13) {
         var3 = var13;
         throw var13;
      } finally {
         if (is != null) {
            if (var3 != null) {
               try {
                  is.close();
               } catch (Throwable var12) {
                  var3.addSuppressed(var12);
               }
            } else {
               is.close();
            }
         }

      }

      byte[] fileBytes = buffer.toByteArray();
      return Base64.getEncoder().encodeToString(fileBytes);
   }

   private static String escapeJson(String text) {
      return text.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
   }

   public static String callGenerativeAI(String prompt, String apiUrl, String apiKey) throws Exception {
      URL url = new URL(apiUrl);
      HttpURLConnection connection = (HttpURLConnection)url.openConnection();
      connection.setRequestMethod("POST");
      connection.setRequestProperty("Content-Type", "application/json");
      connection.setRequestProperty("X-goog-api-key", apiKey);
      connection.setDoOutput(true);
      String requestBody = String.format("{\n  \"contents\": [{\n    \"parts\":[{\"text\": \"%s\" }]\n  }]\n}", prompt);
      System.out.println("ay " + requestBody);

      String var15;
      try {
         OutputStream os = connection.getOutputStream();
         Throwable var7 = null;

         try {
            byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
            int responseCode = connection.getResponseCode();
            System.out.println("Response Code: " + responseCode);
            if (responseCode != 200) {
               System.out.println("Error: " + connection.getResponseMessage());
               BufferedReader br = new BufferedReader(new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
               Throwable var86 = null;

               try {
                  String errorLine;
                  while((errorLine = br.readLine()) != null) {
                     System.err.println("Error Details: " + errorLine);
                  }

                  return null;
               } catch (Throwable var78) {
                  var86 = var78;
                  throw var78;
               } finally {
                  if (br != null) {
                     if (var86 != null) {
                        try {
                           br.close();
                        } catch (Throwable var76) {
                           var86.addSuppressed(var76);
                        }
                     } else {
                        br.close();
                     }
                  }

               }
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
            Throwable var11 = null;

            try {
               StringBuilder response = new StringBuilder();

               String responseLine;
               while((responseLine = br.readLine()) != null) {
                  response.append(responseLine.trim());
               }

               String jsonResponse = response.toString();
               var15 = extractRelevantResponse(jsonResponse);
            } catch (Throwable var80) {
               var11 = var80;
               throw var80;
            } finally {
               if (br != null) {
                  if (var11 != null) {
                     try {
                        br.close();
                     } catch (Throwable var77) {
                        var11.addSuppressed(var77);
                     }
                  } else {
                     br.close();
                  }
               }

            }
         } catch (Throwable var82) {
            var7 = var82;
            throw var82;
         } finally {
            if (os != null) {
               if (var7 != null) {
                  try {
                     os.close();
                  } catch (Throwable var75) {
                     var7.addSuppressed(var75);
                  }
               } else {
                  os.close();
               }
            }

         }
      } finally {
         connection.disconnect();
      }

      return var15;
   }

   public static String callGenerativeAI(String prompt, String apiUrl) throws Exception {
      URL url = new URL(apiUrl);
      HttpURLConnection connection = (HttpURLConnection)url.openConnection();
      connection.setRequestMethod("POST");
      connection.setRequestProperty("Content-Type", "application/json");
      connection.setDoOutput(true);
      String requestBody = String.format("{\n  \"contents\": [{\n    \"parts\":[{\"text\": \"%s\" }]\n  }]\n}", prompt);
      System.out.println("ay " + requestBody);

      String var14;
      try {
         OutputStream os = connection.getOutputStream();
         Throwable var6 = null;

         try {
            byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
            int responseCode = connection.getResponseCode();
            System.out.println("Response Code: " + responseCode);
            if (responseCode != 200) {
               System.out.println("Error: " + connection.getResponseMessage());
               BufferedReader br = new BufferedReader(new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
               Throwable var85 = null;

               try {
                  String errorLine;
                  while((errorLine = br.readLine()) != null) {
                     System.err.println("Error Details: " + errorLine);
                  }

                  return null;
               } catch (Throwable var77) {
                  var85 = var77;
                  throw var77;
               } finally {
                  if (br != null) {
                     if (var85 != null) {
                        try {
                           br.close();
                        } catch (Throwable var75) {
                           var85.addSuppressed(var75);
                        }
                     } else {
                        br.close();
                     }
                  }

               }
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
            Throwable var10 = null;

            try {
               StringBuilder response = new StringBuilder();

               String responseLine;
               while((responseLine = br.readLine()) != null) {
                  response.append(responseLine.trim());
               }

               String jsonResponse = response.toString();
               var14 = extractRelevantResponse(jsonResponse);
            } catch (Throwable var79) {
               var10 = var79;
               throw var79;
            } finally {
               if (br != null) {
                  if (var10 != null) {
                     try {
                        br.close();
                     } catch (Throwable var76) {
                        var10.addSuppressed(var76);
                     }
                  } else {
                     br.close();
                  }
               }

            }
         } catch (Throwable var81) {
            var6 = var81;
            throw var81;
         } finally {
            if (os != null) {
               if (var6 != null) {
                  try {
                     os.close();
                  } catch (Throwable var74) {
                     var6.addSuppressed(var74);
                  }
               } else {
                  os.close();
               }
            }

         }
      } finally {
         connection.disconnect();
      }

      return var14;
   }

   public static String callGenerativeAILocal(String prompt, String apiUrl) throws Exception {
      String ollamaUrl = "http://localhost:11434/api/generate";

      try {
         HttpURLConnection con = (HttpURLConnection)(new URL(ollamaUrl)).openConnection();
         con.setRequestMethod("POST");
         con.setRequestProperty("Content-Type", "application/json");
         con.setDoOutput(true);
         String jsonInput = "{\"model\": \"phi3:3.8b\", \"prompt\": \"" + escapeJson(prompt) + "\", \"stream\": false}";
         OutputStream os = con.getOutputStream();
         Throwable var96 = null;

         try {
            os.write(jsonInput.getBytes(StandardCharsets.UTF_8));
         } catch (Throwable var85) {
            var96 = var85;
            throw var85;
         } finally {
            if (os != null) {
               if (var96 != null) {
                  try {
                     os.close();
                  } catch (Throwable var84) {
                     var96.addSuppressed(var84);
                  }
               } else {
                  os.close();
               }
            }

         }

         int responseCode = con.getResponseCode();
         if (responseCode == 200) {
            BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
            Throwable var99 = null;

            String var103;
            try {
               StringBuilder response = new StringBuilder();

               String line;
               while((line = br.readLine()) != null) {
                  response.append(line.trim());
               }

               var103 = extractRelevantResponse(response.toString());
            } catch (Throwable var90) {
               var99 = var90;
               throw var90;
            } finally {
               if (br != null) {
                  if (var99 != null) {
                     try {
                        br.close();
                     } catch (Throwable var83) {
                        var99.addSuppressed(var83);
                     }
                  } else {
                     br.close();
                  }
               }

            }

            return var103;
         } else {
            System.out.println("Ollama error: " + responseCode);
            throw new Exception("Ollama failed");
         }
      } catch (Exception e) {
         System.out.println("Fallback to Gemini: " + e.getMessage());
         URL url = new URL(apiUrl);
         HttpURLConnection connection = (HttpURLConnection)url.openConnection();
         connection.setRequestMethod("POST");
         connection.setRequestProperty("Content-Type", "application/json");
         connection.setDoOutput(true);
         String requestBody = String.format("{\"contents\": [{\"parts\": [{\"text\": \"%s\"}]}]}", escapeJson(prompt));
         OutputStream os = connection.getOutputStream();
         Throwable response = null;

         try {
            os.write(requestBody.getBytes(StandardCharsets.UTF_8));
         } catch (Throwable var82) {
            response = var82;
            throw var82;
         } finally {
            if (os != null) {
               if (response != null) {
                  try {
                     os.close();
                  } catch (Throwable var81) {
                     response.addSuppressed(var81);
                  }
               } else {
                  os.close();
               }
            }

         }

         int responseCode = connection.getResponseCode();
         if (responseCode == 200) {
            BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
            Throwable line = null;

            String var12;
            try {
               StringBuilder response = new StringBuilder();

               String line;
               while((line = br.readLine()) != null) {
                  response.append(line.trim());
               }

               var12 = extractRelevantResponse(response.toString());
            } catch (Throwable var87) {
               line = var87;
               throw var87;
            } finally {
               if (br != null) {
                  if (line != null) {
                     try {
                        br.close();
                     } catch (Throwable var80) {
                        line.addSuppressed(var80);
                     }
                  } else {
                     br.close();
                  }
               }

            }

            return var12;
         } else {
            throw new Exception("Gemini error: " + responseCode);
         }
      }
   }

   private static String extractRelevantResponse(String jsonResponse) {
      try {
         JsonParser parser = new JsonParser();
         JsonObject jsonObject = parser.parse(jsonResponse).getAsJsonObject();
         JsonArray candidates = jsonObject.getAsJsonArray("candidates");
         if (candidates != null && candidates.size() > 0) {
            JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
            JsonObject content = firstCandidate.getAsJsonObject("content");
            JsonArray parts = content.getAsJsonArray("parts");
            if (parts != null && parts.size() > 0) {
               String text = parts.get(0).getAsJsonObject().get("text").getAsString();
               String cleanedJson2 = text.replaceAll("```json", "").replaceAll("```", "").trim();
               String cleanedJson = cleanedJson2.replaceAll("dictionnaire = ", "").trim();
               cleanedJson = cleanedJson.replaceAll("'(\\w+)':", "\"$1\":");
               cleanedJson = cleanedJson.replaceAll(": '(.*?)'", ": \"$1\"");
               return cleanedJson;
            }
         }
      } catch (Exception e) {
         System.err.println("Error parsing response JSON: " + e.getMessage());
      }

      return null;
   }
}
