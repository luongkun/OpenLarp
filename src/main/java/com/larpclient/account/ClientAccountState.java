package com.larpclient.account;

import com.larpclient.ClientLog;
import com.larpclient.SessionManager;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.UserApiService.UserProperties;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.SocialInteractionsManager;
import net.minecraft.client.realms.RealmsAvailability;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsPeriodicCheckers;
import net.minecraft.client.session.ProfileKeys;
import net.minecraft.client.session.Session;
import net.minecraft.client.session.report.AbuseReportContext;
import net.minecraft.client.session.report.ReporterEnvironment;
import net.minecraft.client.session.telemetry.TelemetryManager;
import net.minecraft.util.ApiServices;

final class ClientAccountState implements AutoCloseable {
   private final Session user;
   private final ApiServices services;
   private final ProfileResult profile;
   private final UserApiService api;
   private final UserProperties properties;
   private final SocialInteractionsManager social;
   private final TelemetryManager telemetry;
   private final ProfileKeys keys;
   private final AbuseReportContext reporting;
   private final RealmsClient realms;
   private final RealmsPeriodicCheckers realmsData;
   private boolean installed;

   private ClientAccountState(
      MinecraftClient client2,
      Session session2,
      ApiServices apiServices2,
      ProfileResult profileResult,
      UserApiService userApiService2,
      UserProperties userProperties,
      SocialInteractionsManager socialInteractionsManager2,
      TelemetryManager telemetryManager2
   ) {
      this.user = session2;
      this.services = apiServices2;
      this.profile = profileResult;
      this.api = userApiService2;
      this.properties = userProperties;
      this.social = socialInteractionsManager2;
      this.telemetry = telemetryManager2;
      this.keys = ProfileKeys.create(userApiService2, session2, client2.runDirectory.toPath());
      this.reporting = AbuseReportContext.create(ReporterEnvironment.ofIntegratedServer(), userApiService2);
      this.realms = new RealmsClient(session2.getSessionId(), session2.getUsername(), client2);
      this.realmsData = new RealmsPeriodicCheckers(this.realms);
   }

   static ClientAccountState prepare(MinecraftClient client3, Session session3) throws Exception {
      YggdrasilAuthenticationService yggdrasilAuthenticationService = new YggdrasilAuthenticationService(client3.getNetworkProxy());
      ApiServices apiServices3 = ApiServices.create(yggdrasilAuthenticationService, client3.runDirectory);
      ProfileResult profileResult2 = apiServices3.sessionService().fetchProfile(session3.getUuidOrNull(), true);
      if (profileResult2 == null) {
         throw new IOException("Minecraft profile is unavailable. Retry later.");
      } else {
         UserApiService userApiService3 = yggdrasilAuthenticationService.createUserApiService(session3.getAccessToken());
         UserProperties userProperties2 = userApiService3.fetchProperties();
         if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException();
         } else {
            TelemetryManager telemetryManager3 = null;

            try {
               SocialInteractionsManager socialInteractionsManager3 = new SocialInteractionsManager(client3, userApiService3);
               telemetryManager3 = new TelemetryManager(client3, userApiService3, session3);
               return new ClientAccountState(client3, session3, apiServices3, profileResult2, userApiService3, userProperties2, socialInteractionsManager3, telemetryManager3);
            } catch (Throwable t) {
               if (telemetryManager3 != null) {
                  telemetryManager3.close();
               }

               throw t;
            }
         }
      }
   }

   static boolean outsideWorld(MinecraftClient client4) {
      return client4.world == null
         && client4.player == null
         && client4.getNetworkHandler() == null
         && client4.getServer() == null
         && client4.interactionManager == null
         && client4.getCameraEntity() == null;
   }

   void install(MinecraftClient client5) {
      if (client5.isOnThread() && outsideWorld(client5)) {
         TelemetryManager telemetryManager4 = client5.telemetryManager;
         client5.apiServices = this.services;
         client5.gameProfileFuture = CompletableFuture.completedFuture(this.profile);
         client5.userApiService = this.api;
         client5.userPropertiesFuture = CompletableFuture.completedFuture(this.properties);
         client5.socialInteractionsManager = this.social;
         client5.telemetryManager = this.telemetry;
         client5.profileKeys = this.keys;
         client5.abuseReportContext = this.reporting;
         client5.realmsPeriodicCheckers = this.realmsData;
         RealmsClient.instance = this.realms;
         RealmsAvailability.currentFuture = null;
         client5.session = this.user;
         this.installed = true;

         try {
            telemetryManager4.close();
         } catch (RuntimeException e2) {
            ClientLog.warn("Accounts", "Previous account service cleanup failed ({}); new account remains active", e2.getClass().getSimpleName());
         }

         SessionManager.init();
         ClientLog.info("Accounts", "Game account changed; existing client license retained, authenticated={}", SessionManager.isAuthorized());

         try {
            client5.updateWindowTitle();
         } catch (RuntimeException e) {
            ClientLog.warn("Accounts", "Window title refresh failed ({}); account switch completed", e.getClass().getSimpleName());
         }

         ClientLog.info("Accounts", "Account applied; profile, signing, privacy, friends and Realms refreshed");
      } else {
         throw new IllegalStateException("Account switching requires the main menu.");
      }
   }

   @Override
   public void close() {
      if (!this.installed) {
         this.telemetry.close();
      }
   }
}
