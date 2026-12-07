package com.larpclient;

public final class AtmosphereCycler {
   private final MenuAtmosphere menuAtmosphere;
   private int intValue;

   public AtmosphereCycler(MenuAtmosphere menuAtmosphere2) {
      this.menuAtmosphere = menuAtmosphere2;
      this.intValue = menuAtmosphere2.ordinal();
   }

   public MenuAtmosphere current() {
      return MenuAtmosphere.values()[this.intValue];
   }

   public MenuAtmosphere getInitial() {
      return this.menuAtmosphere;
   }

   public void select(int i) {
      this.intValue = Math.clamp((long)i, 0, MenuAtmosphere.values().length - 1);
   }

   public void cycle(int i2) {
      this.select(this.intValue + Integer.signum(i2));
   }

   public MenuAtmosphere getMenuAtmosphere() {
      return this.menuAtmosphere;
   }

   public MenuAtmosphere getSelected() {
      return this.current();
   }
}
