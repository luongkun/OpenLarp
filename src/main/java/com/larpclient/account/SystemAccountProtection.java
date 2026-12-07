package com.larpclient.account;

import com.sun.jna.NativeLibrary;
import com.sun.jna.NativeLong;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Crypt32Util;
import com.sun.jna.ptr.PointerByReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class SystemAccountProtection implements AccountVault.Protection {
   private static final byte[] CONTEXT = "LarpClient Microsoft accounts v2".getBytes(StandardCharsets.UTF_8);
   private static final String SERVICE = "com.larpclient.microsoft-accounts";

   @Override
   public byte[] protect(byte[] bs) throws AccountVault.Failure {
      try {
         if (Platform.isWindows()) {
            return envelope(1, Crypt32Util.cryptProtectData(bs, CONTEXT, 1, "Larp Minecraft accounts", null));
         } else {
            String text = UUID.randomUUID().toString();
            if (Platform.isMac()) {
               mac(text, bs);
            } else {
               if (!Platform.isLinux()) {
                  throw new AccountVault.Failure("Automatic account encryption is unavailable on this system.");
               }

               linux(text, bs);
            }

            return envelope(Platform.isMac() ? 2 : 3, text.getBytes(StandardCharsets.US_ASCII));
         }
      } catch (AccountVault.Failure failure) {
         throw failure;
      } catch (LinkageError | RuntimeException e) {
         throw unavailable();
      }
   }

   @Override
   public byte[] unprotect(byte[] bs2) throws AccountVault.Failure {
      try {
         if (bs2.length < 2) {
            throw unavailable();
         } else {
            byte[] bs3 = Arrays.copyOfRange(bs2, 1, bs2.length);
            if (bs2[0] == 1 && Platform.isWindows()) {
               return Crypt32Util.cryptUnprotectData(bs3, CONTEXT, 1, null);
            } else {
               String text2 = new String(bs3, StandardCharsets.US_ASCII);
               if (!UUID.fromString(text2).toString().equals(text2)) {
                  throw unavailable();
               } else if (bs2[0] == 2 && Platform.isMac()) {
                  return mac(text2, null);
               } else if (bs2[0] == 3 && Platform.isLinux()) {
                  return linux(text2, null);
               } else {
                  throw new AccountVault.Failure("These saved accounts belong to another system. Add them again on this computer.");
               }
            }
         }
      } catch (AccountVault.Failure failure2) {
         throw failure2;
      } catch (LinkageError | RuntimeException e2) {
         throw unavailable();
      }
   }

   private static byte[] envelope(int i, byte[] bs4) {
      byte[] bs5 = new byte[bs4.length + 1];
      bs5[0] = (byte)i;
      System.arraycopy(bs4, 0, bs5, 1, bs4.length);
      return bs5;
   }

   private static AccountVault.Failure unavailable() {
      return new AccountVault.Failure("System account storage is unavailable or locked. Unlock your system keychain, then retry.");
   }

   private static Pointer symbol(NativeLibrary nativeLibrary, String text3) {
      return nativeLibrary.getGlobalVariableAddress(text3).getPointer(0L);
   }

   private static void release(NativeLibrary nativeLibrary2, Pointer pointer) {
      if (pointer != null) {
         nativeLibrary2.getFunction("CFRelease").invokeVoid(new Object[]{pointer});
      }
   }

   private static byte[] mac(String text4, byte[] bs6) throws AccountVault.Failure {
      NativeLibrary nativeLibrary3 = NativeLibrary.getInstance("/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation");
      NativeLibrary nativeLibrary4 = NativeLibrary.getInstance("/System/Library/Frameworks/Security.framework/Security");
      Pointer pointer2 = nativeLibrary3.getFunction("CFDictionaryCreateMutable")
         .invokePointer(
            new Object[]{
               null,
               new NativeLong(0L),
               nativeLibrary3.getGlobalVariableAddress("kCFTypeDictionaryKeyCallBacks"),
               nativeLibrary3.getGlobalVariableAddress("kCFTypeDictionaryValueCallBacks")
            }
         );
      ArrayList list = new ArrayList();
      Pointer pointer3 = null;

      byte[] bs7;
      try {
         BiConsumer biConsumer = (arg2, arg3) -> nativeLibrary3.getFunction("CFDictionarySetValue").invokeVoid(new Object[]{pointer2, symbol(nativeLibrary4, (String)arg2), arg3});
         Function fn = arg -> {
            Pointer pointer5 = nativeLibrary3.getFunction("CFStringCreateWithCString").invokePointer(new Object[]{null, arg, 134217984});
            list.add(pointer5);
            return pointer5;
         };
         biConsumer.accept("kSecClass", symbol(nativeLibrary4, "kSecClassGenericPassword"));
         biConsumer.accept("kSecAttrService", (Pointer)fn.apply("com.larpclient.microsoft-accounts"));
         biConsumer.accept("kSecAttrAccount", (Pointer)fn.apply(text4));
         biConsumer.accept("kSecUseAuthenticationUI", symbol(nativeLibrary4, "kSecUseAuthenticationUIFail"));
         if (bs6 != null) {
            Pointer pointer4 = nativeLibrary3.getFunction("CFDataCreate").invokePointer(new Object[]{null, bs6, new NativeLong(bs6.length)});
            list.add(pointer4);
            biConsumer.accept("kSecValueData", pointer4);
            biConsumer.accept("kSecAttrLabel", (Pointer)fn.apply("Larp Minecraft accounts"));
            int i3 = nativeLibrary4.getFunction("SecItemAdd").invokeInt(new Object[]{pointer2, null});
            if (i3 != 0) {
               throw unavailable();
            }

            return null;
         }

         biConsumer.accept("kSecReturnData", symbol(nativeLibrary3, "kCFBooleanTrue"));
         biConsumer.accept("kSecMatchLimit", symbol(nativeLibrary4, "kSecMatchLimitOne"));
         PointerByReference pointerByReference = new PointerByReference();
         int i2 = nativeLibrary4.getFunction("SecItemCopyMatching").invokeInt(new Object[]{pointer2, pointerByReference});
         pointer3 = pointerByReference.getValue();
         if (i2 != 0 || pointer3 == null) {
            throw unavailable();
         }

         long l = ((NativeLong)nativeLibrary3.getFunction("CFDataGetLength").invoke(NativeLong.class, new Object[]{pointer3})).longValue();
         if (l != 32L) {
            throw unavailable();
         }

         bs7 = nativeLibrary3.getFunction("CFDataGetBytePtr").invokePointer(new Object[]{pointer3}).getByteArray(0L, 32);
      } finally {
         release(nativeLibrary3, pointer3);
         release(nativeLibrary3, pointer2);

         for (Pointer pointer6 : (Iterable<Pointer>) (Iterable<?>) list) {
            release(nativeLibrary3, pointer6);
         }
      }

      return bs7;
   }

   private static byte[] linux(String text5, byte[] bs8) throws AccountVault.Failure {
      NativeLibrary nativeLibrary5 = NativeLibrary.getInstance("secret-1");
      NativeLibrary nativeLibrary6 = NativeLibrary.getInstance("gio-2.0");
      NativeLibrary nativeLibrary7 = NativeLibrary.getInstance("gobject-2.0");
      NativeLibrary nativeLibrary8 = NativeLibrary.getInstance("glib-2.0");
      Pointer pointer7 = nativeLibrary5.getFunction("secret_schema_new").invokePointer(new Object[]{"com.larpclient.microsoft-accounts", 0, "vault", 0, null});
      Pointer pointer8 = nativeLibrary6.getFunction("g_cancellable_new").invokePointer(new Object[0]);
      PointerByReference pointerByReference2 = new PointerByReference();
      Object obj = new Object();
      Pointer[] pointers = new Pointer[]{pointer8};
      CompletableFuture.delayedExecutor(30L, TimeUnit.SECONDS).execute(() -> {
         synchronized (obj) {
            if (pointers[0] != null) {
               nativeLibrary6.getFunction("g_cancellable_cancel").invokeVoid(new Object[]{pointers[0]});
            }
         }
      });
      Pointer pointer9 = null;

      byte[] bs11;
      try {
         if (bs8 != null) {
            int i5 = nativeLibrary5.getFunction("secret_password_store_sync")
               .invokeInt(new Object[]{pointer7, "default", "Larp Minecraft accounts", Base64.getEncoder().encodeToString(bs8), pointer8, pointerByReference2, "vault", text5, null});
            if (i5 == 0 || pointerByReference2.getValue() != null) {
               throw unavailable();
            }

            return null;
         }

         pointer9 = nativeLibrary5.getFunction("secret_password_lookup_sync").invokePointer(new Object[]{pointer7, pointer8, pointerByReference2, "vault", text5, null});
         if (pointer9 == null || pointerByReference2.getValue() != null) {
            throw unavailable();
         }

         byte[] bs9 = new byte[44];

         byte[] bs10;
         try {
            for (int i4 = 0; i4 < 44; i4++) {
               bs9[i4] = pointer9.getByte(i4);
               if (bs9[i4] == 0) {
                  throw unavailable();
               }
            }

            if (pointer9.getByte(44L) != 0) {
               throw unavailable();
            }

            bs10 = Base64.getDecoder().decode(bs9);
         } finally {
            Arrays.fill(bs9, (byte)0);
         }

         if (bs10.length != 32) {
            Arrays.fill(bs10, (byte)0);
            throw unavailable();
         }

         bs11 = bs10;
      } finally {
         if (pointer9 != null) {
            nativeLibrary5.getFunction("secret_password_free").invokeVoid(new Object[]{pointer9});
         }

         if (pointerByReference2.getValue() != null) {
            nativeLibrary8.getFunction("g_error_free").invokeVoid(new Object[]{pointerByReference2.getValue()});
         }

         nativeLibrary5.getFunction("secret_schema_unref").invokeVoid(new Object[]{pointer7});
         synchronized (obj) {
            pointers[0] = null;
            nativeLibrary7.getFunction("g_object_unref").invokeVoid(new Object[]{pointer8});
         }
      }

      return bs11;
   }
}
