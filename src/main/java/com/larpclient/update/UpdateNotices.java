package com.larpclient.update;

final class UpdateNotices {
   private UpdateNotices() {
   }

   static String key(UpdateService.Snapshot snapshot, String text, String text2) {
      if (snapshot == null) {
         return "";
      } else if (snapshot.state() != UpdateService.State.QUEUED && snapshot.state() != UpdateService.State.READY && snapshot.state() != UpdateService.State.DOWNLOADING) {
         if (snapshot.installedNotice().isEmpty() || snapshot.installedNotice().equals(text) && !snapshot.installedNotice().equals(text2)) {
            return snapshot.state() == UpdateService.State.AVAILABLE && snapshot.release() != null ? "release:" + snapshot.release().releaseId() : "";
         } else {
            return "installed:" + snapshot.installedNotice();
         }
      } else {
         return "pending:" + (snapshot.release() == null ? "" : snapshot.release().releaseId());
      }
   }

   static boolean visible(String text3, String text4, String text5) {
      return !text3.isEmpty() && !text3.equals(text4) && (!text3.startsWith("release:") || !text3.substring(8).equals(text5));
   }
}
