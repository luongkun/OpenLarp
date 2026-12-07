package com.larpclient;

public interface RobloxAvatarAccess {
   int INT_VALUE = 0;
   int INT_VALUE2 = 1;
   int INT_VALUE3 = 2;

   int larp$headless();

   KorbloxLegs larp$korblox();

   void larp$roblox(int var1, KorbloxLegs var2);
}
