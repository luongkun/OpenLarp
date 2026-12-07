package com.larpclient;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.channel.PendingWriteQueue;
import io.netty.util.ReferenceCountUtil;
import io.netty.util.concurrent.ScheduledFuture;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

public final class ProxyChannelHandler extends ChannelDuplexHandler {
   public static final String TEXT = "larp_proxy";
   static final int INT_VALUE = 10;
   static final int INT_VALUE2 = 8192;
   private final ProxyValidation.Active active;
   private InetSocketAddress inetSocketAddress;
   private ChannelPromise channelPromise;
   private PendingWriteQueue pendingWriteQueue;
   private ByteBuf byteBuf = Unpooled.EMPTY_BUFFER;
   private ScheduledFuture<?> scheduledFuture;
   private boolean z;
   private boolean x;
   private boolean flag;
   private int intValue;

   public ProxyChannelHandler(ProxyValidation.Active active2) {
      this.active = active2;
   }

   public void handlerAdded(ChannelHandlerContext channelHandlerContext) {
      this.pendingWriteQueue = new PendingWriteQueue(channelHandlerContext);
   }

   public void connect(ChannelHandlerContext channelHandlerContext2, SocketAddress socketAddress, SocketAddress socketAddress2, ChannelPromise channelPromise2) {
      if (this.inetSocketAddress != null) {
         channelPromise2.setFailure(new ProxyChannelHandler.IOExceptionImpl("Proxy connection was already started"));
      } else if (socketAddress instanceof InetSocketAddress inetSocketAddress2) {
         this.inetSocketAddress = inetSocketAddress2;
         this.channelPromise = channelPromise2;
         channelPromise2.addListener(arg2 -> {
            if (arg2.isCancelled()) {
               channelHandlerContext2.close();
            }
         });
         ChannelPromise channelPromise3 = channelHandlerContext2.newPromise();
         channelPromise3.addListener(arg -> {
            if (!arg.isSuccess() && !arg.isCancelled()) {
               this.fail(channelHandlerContext2, new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "could not reach the proxy", arg.cause()));
            }
         });
         channelHandlerContext2.connect(this.active.address(), socketAddress2, channelPromise3);
      } else {
         channelPromise2.setFailure(new ProxyChannelHandler.IOExceptionImpl("Proxy destinations must be network addresses"));
      }
   }

   public void channelActive(ChannelHandlerContext channelHandlerContext3) {
      this.scheduledFuture = channelHandlerContext3.executor()
         .schedule(() -> this.fail(channelHandlerContext3, new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy did not answer in time")), 10L, TimeUnit.SECONDS);

      try {
         this.sendRequest(channelHandlerContext3);
      } catch (ProxyChannelHandler.IOExceptionImpl iOExceptionImpl) {
         this.fail(channelHandlerContext3, iOExceptionImpl);
      }
   }

   public void channelRead(ChannelHandlerContext channelHandlerContext4, Object obj) {
      if (this.z) {
         channelHandlerContext4.fireChannelRead(obj);
      } else if (obj instanceof ByteBuf byteBuf2) {
         if (this.x) {
            byteBuf2.release();
         } else {
            if (this.byteBuf.isReadable()) {
               this.byteBuf = Unpooled.wrappedBuffer(new ByteBuf[]{this.byteBuf, byteBuf2});
            } else {
               this.byteBuf.release();
               this.byteBuf = byteBuf2;
            }

            try {
               if (this.byteBuf.readableBytes() > 8192) {
                  throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy sent an oversized reply");
               }

               while (!this.z && !this.x && this.socks4Response(channelHandlerContext4)) {
               }
            } catch (ProxyChannelHandler.IOExceptionImpl iOExceptionImpl2) {
               this.fail(channelHandlerContext4, iOExceptionImpl2);
            }
         }
      } else {
         ReferenceCountUtil.release(obj);
      }
   }

   public void channelInactive(ChannelHandlerContext channelHandlerContext5) throws Exception {
      if (this.z) {
         super.channelInactive(channelHandlerContext5);
      } else {
         this.fail(channelHandlerContext5, new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy closed the connection"));
      }
   }

   public void exceptionCaught(ChannelHandlerContext channelHandlerContext6, Throwable t) {
      if (this.z) {
         channelHandlerContext6.fireExceptionCaught(t);
      } else {
         this.fail(
            channelHandlerContext6,
            t instanceof ProxyChannelHandler.IOExceptionImpl iOExceptionImpl3
               ? iOExceptionImpl3
               : new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy connection failed", t)
         );
      }
   }

   public void write(ChannelHandlerContext channelHandlerContext7, Object obj2, ChannelPromise channelPromise4) {
      if (this.z) {
         channelHandlerContext7.write(obj2, channelPromise4);
      } else if (this.x) {
         ReferenceCountUtil.release(obj2);
         channelPromise4.setFailure(new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy connection failed"));
      } else {
         this.pendingWriteQueue.add(obj2, channelPromise4);
      }
   }

   public void flush(ChannelHandlerContext channelHandlerContext8) {
      if (this.z) {
         channelHandlerContext8.flush();
      } else {
         this.flag = true;
      }
   }

   public void handlerRemoved(ChannelHandlerContext channelHandlerContext9) {
      if (this.scheduledFuture != null) {
         this.scheduledFuture.cancel(false);
      }

      if (!this.z) {
         if (!this.pendingWriteQueue.isEmpty()) {
            this.pendingWriteQueue.removeAndFailAll(new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy connection closed"));
         }

         if (this.byteBuf.refCnt() > 0 && this.byteBuf != Unpooled.EMPTY_BUFFER) {
            this.byteBuf.release();
         }

         this.byteBuf = Unpooled.EMPTY_BUFFER;
      }
   }

   private void sendRequest(ChannelHandlerContext channelHandlerContext10) throws ProxyChannelHandler.IOExceptionImpl {
      ProxyValidation proxyValidation = this.active.settings();
      ByteBuf byteBuf3 = channelHandlerContext10.alloc().buffer();
      switch (proxyValidation.type()) {
         case SOCKS5:
            if (proxyValidation.authenticated()) {
               byteBuf3.writeBytes(new byte[]{5, 2, 0, 2});
            } else {
               byteBuf3.writeBytes(new byte[]{5, 1, 0});
            }
            break;
         case SOCKS4:
            byteBuf3.writeByte(4).writeByte(1).writeShort(this.inetSocketAddress.getPort());
            byte[] bs2 = proxyValidation.username().getBytes(StandardCharsets.UTF_8);
            if (this.inetSocketAddress.isUnresolved()) {
               byte[] bs = hostBytes(this.inetSocketAddress.getHostString());
               byteBuf3.writeBytes(new byte[]{0, 0, 0, 1}).writeBytes(bs2).writeByte(0).writeBytes(bs).writeByte(0);
            } else {
               if (!(this.inetSocketAddress.getAddress() instanceof Inet4Address inet4Address)) {
                  byteBuf3.release();
                  throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "SOCKS4 proxies cannot reach IPv6 servers");
               }

               byteBuf3.writeBytes(inet4Address.getAddress()).writeBytes(bs2).writeByte(0);
            }
            break;
         case HTTP:
            String text = hostPort(this.inetSocketAddress);
            StringBuilder builder = new StringBuilder("CONNECT ").append(text).append(" HTTP/1.1\r\nHost: ").append(text).append("\r\n");
            if (proxyValidation.authenticated()) {
               builder.append("Proxy-Authorization: Basic ")
                  .append(Base64.getEncoder().encodeToString((proxyValidation.username() + ":" + proxyValidation.password()).getBytes(StandardCharsets.UTF_8)))
                  .append("\r\n");
            }

            byteBuf3.writeBytes(builder.append("\r\n").toString().getBytes(StandardCharsets.ISO_8859_1));
      }

      channelHandlerContext10.writeAndFlush(byteBuf3).addListener(arg3 -> {
         if (!arg3.isSuccess()) {
            this.fail(channelHandlerContext10, new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "could not talk to the proxy", arg3.cause()));
         }
      });
   }

   private boolean socks4Response(ChannelHandlerContext channelHandlerContext11) throws ProxyChannelHandler.IOExceptionImpl {
      ProxyValidation proxyValidation2 = this.active.settings();
      switch (proxyValidation2.type()) {
         case SOCKS5:
            return this.socks5Auth(channelHandlerContext11, proxyValidation2);
         case SOCKS4:
            if (this.byteBuf.readableBytes() < 8) {
               return false;
            } else {
               short s = this.byteBuf.readUnsignedByte();
               short s2 = this.byteBuf.readUnsignedByte();
               this.byteBuf.skipBytes(6);
               if (s != 0) {
                  throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy does not speak SOCKS4");
               } else {
                  if (s2 == 90) {
                     this.complete(channelHandlerContext11);
                     return true;
                  }

                  throw new ProxyChannelHandler.IOExceptionImpl(
                     this.prefix() + (s2 != 92 && s2 != 93 ? "the proxy refused the connection" : "the proxy rejected the user ID")
                  );
               }
            }
         case HTTP:
            int i = this.lineEnd();
            if (i < 0) {
               return false;
            } else {
               String text2 = this.byteBuf.readCharSequence(i + 4 - this.byteBuf.readerIndex(), StandardCharsets.ISO_8859_1).toString();
               String text3 = text2.substring(0, Math.max(0, text2.indexOf("\r\n")));
               String[] texts = text3.split(" ", 3);
               if (texts.length >= 2 && texts[0].startsWith("HTTP/1.")) {
                  int i2;
                  try {
                     i2 = Integer.parseInt(texts[1]);
                  } catch (NumberFormatException numberFormatException) {
                     throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy sent an invalid reply");
                  }

                  if (i2 == 407) {
                     throw new ProxyChannelHandler.IOExceptionImpl(
                        this.prefix() + (proxyValidation2.authenticated() ? "the proxy rejected the username or password" : "the proxy needs a username and password")
                     );
                  }

                  if (i2 / 100 != 2) {
                     throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy refused the connection (HTTP " + i2 + ")");
                  }

                  this.complete(channelHandlerContext11);
                  return true;
               }

               throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy does not speak HTTP CONNECT");
            }
         default:
            return false;
      }
   }

   private boolean socks5Auth(ChannelHandlerContext channelHandlerContext12, ProxyValidation proxyValidation3) throws ProxyChannelHandler.IOExceptionImpl {
      if (this.intValue == 0) {
         if (this.byteBuf.readableBytes() < 2) {
            return false;
         } else {
            short s5 = this.byteBuf.readUnsignedByte();
            short s6 = this.byteBuf.readUnsignedByte();
            if (s5 != 5) {
               throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy does not speak SOCKS5");
            } else if (s6 == 2 && proxyValidation3.authenticated()) {
               byte[] bs3 = proxyValidation3.username().getBytes(StandardCharsets.UTF_8);
               byte[] bs4 = proxyValidation3.password().getBytes(StandardCharsets.UTF_8);
               channelHandlerContext12.writeAndFlush(channelHandlerContext12.alloc().buffer().writeByte(1).writeByte(bs3.length).writeBytes(bs3).writeByte(bs4.length).writeBytes(bs4));
               this.intValue = 1;
               return true;
            } else if (s6 != 0) {
               throw new ProxyChannelHandler.IOExceptionImpl(
                  this.prefix()
                     + (
                        s6 == 255
                           ? (proxyValidation3.authenticated() ? "the proxy refused these login methods" : "the proxy needs a username and password")
                           : "the proxy chose an unsupported login method"
                     )
               );
            } else {
               this.socks5Connect(channelHandlerContext12);
               this.intValue = 2;
               return true;
            }
         }
      } else if (this.intValue == 1) {
         if (this.byteBuf.readableBytes() < 2) {
            return false;
         } else {
            this.byteBuf.readUnsignedByte();
            if (this.byteBuf.readUnsignedByte() != 0) {
               throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy rejected the username or password");
            } else {
               this.socks5Connect(channelHandlerContext12);
               this.intValue = 2;
               return true;
            }
         }
      } else if (this.byteBuf.readableBytes() < 5) {
         return false;
      } else {
         int i3 = this.byteBuf.readerIndex();
         short s3 = this.byteBuf.getUnsignedByte(i3 + 3);

         int i4 = switch (s3) {
            case 1 -> 10;
            default -> -1;
            case 3 -> 7 + this.byteBuf.getUnsignedByte(i3 + 4);
            case 4 -> 22;
         };
         if (this.byteBuf.getUnsignedByte(i3) != 5) {
            throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy does not speak SOCKS5");
         } else {
            short s4 = this.byteBuf.getUnsignedByte(i3 + 1);
            if (s4 != 0) {
               throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + socksError(s4));
            } else if (i4 < 0) {
               throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy sent an invalid reply");
            } else if (this.byteBuf.readableBytes() < i4) {
               return false;
            } else {
               this.byteBuf.skipBytes(i4);
               this.complete(channelHandlerContext12);
               return true;
            }
         }
      }
   }

   private void socks5Connect(ChannelHandlerContext channelHandlerContext13) throws ProxyChannelHandler.IOExceptionImpl {
      ByteBuf byteBuf4 = channelHandlerContext13.alloc().buffer().writeBytes(new byte[]{5, 1, 0});
      if (this.inetSocketAddress.isUnresolved()) {
         byte[] bs5 = hostBytes(this.inetSocketAddress.getHostString());
         if (bs5.length > 255) {
            byteBuf4.release();
            throw new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the server name is too long for SOCKS5");
         }

         byteBuf4.writeByte(3).writeByte(bs5.length).writeBytes(bs5);
      } else if (this.inetSocketAddress.getAddress() instanceof Inet6Address inet6Address) {
         byteBuf4.writeByte(4).writeBytes(inet6Address.getAddress());
      } else {
         byteBuf4.writeByte(1).writeBytes(this.inetSocketAddress.getAddress().getAddress());
      }

      byteBuf4.writeShort(this.inetSocketAddress.getPort());
      channelHandlerContext13.writeAndFlush(byteBuf4);
   }

   private void complete(ChannelHandlerContext channelHandlerContext14) {
      if (this.scheduledFuture != null) {
         this.scheduledFuture.cancel(false);
      }

      this.z = true;
      ByteBuf byteBuf5 = this.byteBuf;
      this.byteBuf = Unpooled.EMPTY_BUFFER;
      if (!this.channelPromise.trySuccess()) {
         byteBuf5.release();
         channelHandlerContext14.close();
      } else {
         channelHandlerContext14.fireChannelActive();
         this.pendingWriteQueue.removeAndWriteAll();
         if (this.flag) {
            channelHandlerContext14.flush();
         }

         if (byteBuf5.isReadable()) {
            channelHandlerContext14.fireChannelRead(byteBuf5);
         } else {
            byteBuf5.release();
         }

         channelHandlerContext14.pipeline().remove(this);
      }
   }

   private void fail(ChannelHandlerContext channelHandlerContext15, Throwable t2) {
      if (!this.z && !this.x) {
         this.x = true;
         if (this.scheduledFuture != null) {
            this.scheduledFuture.cancel(false);
         }

         ProxyChannelHandler.IOExceptionImpl iOExceptionImpl4 = t2 instanceof ProxyChannelHandler.IOExceptionImpl iOExceptionImpl5
            ? iOExceptionImpl5
            : new ProxyChannelHandler.IOExceptionImpl(this.prefix() + "the proxy connection failed", t2);
         if (this.channelPromise != null) {
            this.channelPromise.tryFailure(iOExceptionImpl4);
         }

         if (!this.pendingWriteQueue.isEmpty()) {
            this.pendingWriteQueue.removeAndFailAll(iOExceptionImpl4);
         }

         channelHandlerContext15.close();
      }
   }

   private int lineEnd() {
      int i5 = this.byteBuf.readerIndex();
      int i6 = this.byteBuf.writerIndex() - 3;

      for (int i7 = i5; i7 < i6; i7++) {
         if (this.byteBuf.getByte(i7) == 13
            && this.byteBuf.getByte(i7 + 1) == 10
            && this.byteBuf.getByte(i7 + 2) == 13
            && this.byteBuf.getByte(i7 + 3) == 10) {
            return i7;
         }
      }

      return -1;
   }

   private String prefix() {
      return "Proxy " + this.active.settings().label() + ": ";
   }

   private static byte[] hostBytes(String text4) throws ProxyChannelHandler.IOExceptionImpl {
      if (!text4.matches("[A-Za-z0-9.-]{1,253}")) {
         throw new ProxyChannelHandler.IOExceptionImpl("Proxy destinations must be ASCII host names");
      } else {
         return text4.getBytes(StandardCharsets.US_ASCII);
      }
   }

   static String hostPort(InetSocketAddress inetSocketAddress3) {
      String text5 = inetSocketAddress3.isUnresolved() ? inetSocketAddress3.getHostString() : inetSocketAddress3.getAddress().getHostAddress();
      return (text5.indexOf(58) >= 0 ? "[" + text5 + "]" : text5) + ":" + inetSocketAddress3.getPort();
   }

   static String socksError(int i8) {
      return switch (i8) {
         case 1 -> "the proxy failed";
         case 2 -> "the proxy does not allow this connection";
         case 3 -> "the proxy cannot reach that network";
         case 4 -> "the proxy cannot reach that server";
         case 5 -> "the server refused the connection through the proxy";
         case 6 -> "the proxy connection expired";
         case 7 -> "the proxy does not support connect requests";
         case 8 -> "the proxy does not support this address type";
         default -> "the proxy refused the connection (SOCKS5 reply " + i8 + ")";
      };
   }

   public static final class IOExceptionImpl extends IOException {
      public IOExceptionImpl(String text6) {
         super(text6);
      }

      public IOExceptionImpl(String text7, Throwable t3) {
         super(text7, t3);
      }
   }
}
