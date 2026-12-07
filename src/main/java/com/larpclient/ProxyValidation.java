package com.larpclient;

import com.google.gson.JsonObject;
import java.net.IDN;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public record ProxyValidation(UUID id, ProxyValidation.Protocol type, String host, int port, String username, String password) {
   public static final int MAX_CREDENTIAL = 255;

   public ProxyValidation(UUID id, ProxyValidation.Protocol type, String host, int port, String username, String password) {
      Objects.requireNonNull(id);
      Objects.requireNonNull(type);
      host = host(host);
      if (port >= 1 && port <= 65535) {
         username = username == null ? "" : username;
         password = password == null ? "" : password;
         if (username.getBytes(StandardCharsets.UTF_8).length > 255 || password.getBytes(StandardCharsets.UTF_8).length > 255) {
            throw new IllegalArgumentException("Proxy usernames and passwords are limited to 255 bytes.");
         } else if (username.chars().anyMatch(Character::isISOControl) || password.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Proxy credentials cannot contain control characters.");
         } else if (type == ProxyValidation.Protocol.SOCKS4 && !password.isEmpty()) {
            throw new IllegalArgumentException("SOCKS4 proxies use a user ID only, without a password.");
         } else if (type == ProxyValidation.Protocol.HTTP && username.contains(":")) {
            throw new IllegalArgumentException("HTTP proxy usernames cannot contain a colon.");
         } else {
            this.id = id;
            this.type = type;
            this.host = host;
            this.port = port;
            this.username = username;
            this.password = password;
         }
      } else {
         throw new IllegalArgumentException("Use a proxy port from 1 to 65535.");
      }
   }

   public boolean authenticated() {
      return !this.username.isEmpty() || !this.password.isEmpty();
   }

   public String label() {
      return this.type.text + " " + this.endpoint();
   }

   public String endpoint() {
      return (this.host.indexOf(58) >= 0 ? "[" + this.host + "]" : this.host) + ":" + this.port;
   }

   @Override
   public String toString() {
      return "Saved proxy " + this.label();
   }

   public ProxyValidation.Active resolve() throws UnknownHostException {
      return new ProxyValidation.Active(this, new InetSocketAddress(InetAddress.getByName(this.host), this.port));
   }

   public JsonObject json() {
      JsonObject json2 = new JsonObject();
      json2.addProperty("id", this.id.toString());
      json2.addProperty("type", this.type.name());
      json2.addProperty("host", this.host);
      json2.addProperty("port", this.port);
      if (!this.username.isEmpty()) {
         json2.addProperty("username", this.username);
      }

      if (!this.password.isEmpty()) {
         json2.addProperty("password", this.password);
      }

      return json2;
   }

   public static ProxyValidation fromJson(JsonObject json3) {
      return new ProxyValidation(
         UUID.fromString(json3.get("id").getAsString()),
         ProxyValidation.Protocol.valueOf(json3.get("type").getAsString()),
         json3.get("host").getAsString(),
         json3.get("port").getAsInt(),
         json3.has("username") ? json3.get("username").getAsString() : "",
         json3.has("password") ? json3.get("password").getAsString() : ""
      );
   }

   public static ProxyValidation parse(ProxyValidation.Protocol protocol, String text2, String text3, String text4) {
      String text5 = text2 == null ? "" : text2.strip();
      if (text5.isEmpty()) {
         throw new IllegalArgumentException("Enter the proxy host and port.");
      } else {
         String text6 = text5;
         int i = protocol.intValue;
         if (text5.startsWith("[")) {
            int i2 = text5.indexOf(93);
            if (i2 < 0) {
               throw new IllegalArgumentException("Close the IPv6 address with ].");
            }

            text6 = text5.substring(1, i2);
            String text7 = text5.substring(i2 + 1);
            if (!text7.isEmpty()) {
               if (!text7.startsWith(":")) {
                  throw new IllegalArgumentException("Use [address]:port for IPv6 proxies.");
               }

               i = port(text7.substring(1));
            }
         } else if (text5.chars().filter(arg -> arg == 58).count() == 1L) {
            text6 = text5.substring(0, text5.indexOf(58));
            i = port(text5.substring(text5.indexOf(58) + 1));
         }

         return new ProxyValidation(UUID.randomUUID(), protocol, text6, i, text3 == null ? "" : text3.strip(), text4 == null ? "" : text4);
      }
   }

   public static ProxyValidation.Split split(String text8, ProxyValidation.Protocol protocol2) {
      String text9 = text8 == null ? "" : text8.strip();
      ProxyValidation.Protocol protocol3 = protocol2;
      int i3 = text9.indexOf("://");
      if (i3 > 0) {
         String text10 = text9.substring(0, i3).toLowerCase(Locale.ROOT);

         protocol3 = switch (text10) {
            case "socks5", "socks5h", "socks" -> ProxyValidation.Protocol.SOCKS5;
            case "socks4", "socks4a" -> ProxyValidation.Protocol.SOCKS4;
            case "http", "https" -> ProxyValidation.Protocol.HTTP;
            default -> null;
         };
         if (protocol3 == null) {
            return null;
         }

         text9 = text9.substring(i3 + 3);
         if (text9.endsWith("/")) {
            text9 = text9.substring(0, text9.length() - 1);
         }
      }

      int text10 = text9.lastIndexOf(64);
      if (text10 > 0) {
         String text11 = text9.substring(0, text10);
         int i4 = text11.indexOf(58);
         return new ProxyValidation.Split(
            protocol3, text9.substring(text10 + 1), i4 < 0 ? text11 : text11.substring(0, i4), i4 < 0 ? "" : text11.substring(i4 + 1)
         );
      } else {
         if (!text9.startsWith("[")) {
            String[] texts = text9.split(":", 4);
            if (texts.length == 4) {
               return new ProxyValidation.Split(protocol3, texts[0] + ":" + texts[1], texts[2], texts[3]);
            }
         }

         return i3 > 0 ? new ProxyValidation.Split(protocol3, text9, "", "") : null;
      }
   }

   private static int port(String text12) {
      try {
         int i5 = Integer.parseInt(text12.strip());
         if (i5 >= 1 && i5 <= 65535) {
            return i5;
         }
      } catch (NumberFormatException numberFormatException) {
      }

      throw new IllegalArgumentException("Use a proxy port from 1 to 65535.");
   }

   private static String host(String text13) {
      String text14 = text13 == null ? "" : text13.strip();
      if (text14.startsWith("[") && text14.endsWith("]")) {
         text14 = text14.substring(1, text14.length() - 1);
      }

      if (text14.isEmpty()) {
         throw new IllegalArgumentException("Enter the proxy host and port.");
      } else if (text14.indexOf(58) >= 0) {
         if (!text14.matches("[0-9A-Fa-f:.]{2,45}")) {
            throw new IllegalArgumentException("That IPv6 proxy address is not valid.");
         } else {
            return text14.toLowerCase(Locale.ROOT);
         }
      } else {
         String text15;
         try {
            text15 = IDN.toASCII(text14, 2);
         } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("That proxy host name is not valid.");
         }

         if (text15.length() <= 253 && text15.matches("[A-Za-z0-9.-]+") && !text15.startsWith(".") && !text15.contains("..")) {
            return text15.toLowerCase(Locale.ROOT);
         } else {
            throw new IllegalArgumentException("That proxy host name is not valid.");
         }
      }
   }

   public record Active(ProxyValidation settings, InetSocketAddress address) {
      public Active(ProxyValidation settings, InetSocketAddress address) {
         Objects.requireNonNull(settings);
         if (Objects.requireNonNull(address).isUnresolved()) {
            throw new IllegalArgumentException("Unresolved proxy address");
         } else {
            this.settings = settings;
            this.address = address;
         }
      }

      @Override
      public String toString() {
         return this.settings.label();
      }
   }

   public static enum Protocol {
      SOCKS5("SOCKS5", 1080),
      SOCKS4("SOCKS4", 1080),
      HTTP("HTTP", 8080);

      public final String text;
      public final int intValue;

      private Protocol(String text16, int i6) {
         this.text = text16;
         this.intValue = i6;
      }
   }

   public record Split(ProxyValidation.Protocol type, String address, String username, String password) {
   }
}
