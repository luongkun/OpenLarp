package com.larpclient;

import com.larpclient.account.AccountVault;
import com.larpclient.account.MicrosoftAccounts;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.session.Session;
import net.minecraft.text.OrderedText;

public final class AccountPopupController {
   static final UUID U_UID = new UUID(0L, 0L);
   private static final int INT_VALUE = -2;
   private static final int INT_VALUE2 = 20;
   private final Screen screen;
   private final MicrosoftAccounts microsoftAccounts = MicrosoftAccounts.INSTANCE;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final TextInputWidget textInputWidget;
   private final TextInputWidget textInputWidget2;
   private final TextInputWidget textInputWidget3;
   private final TextInputWidget textInputWidget4;
   private MenuLayout.Rect rect = new MenuLayout.Rect(8, 8, 120, 22);
   private AccountPopupController.Tab tab = AccountPopupController.Tab.ACCOUNTS;
   private ProxyValidation.Protocol protocol = ProxyValidation.Protocol.SOCKS5;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private int intValue5;
   private int intValue6 = Integer.MIN_VALUE;
   private int intValue7;
   private String text = "";
   private UUID uUID;
   private Session session;

   public AccountPopupController(Screen screen2) {
      this.screen = screen2;
      this.textInputWidget = new TextInputWidget("Paste access token", arg -> this.text = "", 8192).getTextInputWidget().onSubmit(this::submitToken);
      this.textInputWidget2 = new TextInputWidget("Proxy host:port", this::fillProxyForm, 300).onSubmit(this::saveProxyForm);
      this.textInputWidget3 = new TextInputWidget("Username (optional)", arg -> this.text = "", 255).onSubmit(this::saveProxyForm);
      this.textInputWidget4 = new TextInputWidget("Password (optional)", arg -> this.text = "", 255).getTextInputWidget().onSubmit(this::saveProxyForm);
   }

   public boolean isOpen() {
      return this.flag;
   }

   public void setRect(MenuLayout.Rect rect2) {
      this.rect = rect2;
   }

   public void open() {
      if (this.flag) {
         this.close();
      } else {
         this.flag = true;
         this.flag3 = false;
         this.uUID = null;
         this.flag2 = false;
         this.intValue2 = this.intValue3 = 0;
         this.tab = AccountPopupController.Tab.ACCOUNTS;
         this.resetInputs();
         this.session = MinecraftClient.getInstance().getSession();
         this.animatedValue.snapTo(0.0);
         this.microsoftAccounts.open(this.screen);
      }
   }

   public void close() {
      if (this.flag) {
         this.microsoftAccounts.cancel(this.screen);
      }

      this.flag = false;
      this.flag3 = false;
      this.uUID = null;
      this.tab = AccountPopupController.Tab.ACCOUNTS;
      this.resetInputs();
   }

   public static List<AccountPopupController.Snapshot3> buildSessionRows(Session session2, Session session3, List<AccountVault.Entry> list2, boolean flag4) {
      LinkedHashMap map = new LinkedHashMap();
      AccountVault.Entry entry = list2.stream().filter(arg2 -> arg2.id().equals(session2.getUuidOrNull())).findFirst().orElse(null);
      map.put(
         session2.getUuidOrNull(),
         new AccountPopupController.Snapshot3(
            session2.getUuidOrNull(), session2.getUsername(), true, entry != null, false, entry == null ? "" : describeTokenExpiry(entry)
         )
      );

      for (AccountVault.Entry entry2 : list2) {
         map.putIfAbsent(entry2.id(), new AccountPopupController.Snapshot3(entry2.id(), entry2.name(), false, true, false, describeTokenExpiry(entry2)));
      }

      if (flag4 && session3 != null) {
         map.putIfAbsent(session3.getUuidOrNull(), new AccountPopupController.Snapshot3(session3.getUuidOrNull(), session3.getUsername(), false, false, true, ""));
      }

      return List.copyOf(map.values());
   }

   public static List<AccountPopupController.Snapshot3> buildProxyRows(List<ProxyValidation> list3, UUID uuid) {
      ArrayList list4 = new ArrayList();
      list4.add(new AccountPopupController.Snapshot3(U_UID, "No proxy", uuid == null, false, false, "Direct"));

      for (ProxyValidation proxyValidation : list3) {
         list4.add(new AccountPopupController.Snapshot3(proxyValidation.id(), proxyValidation.label(), proxyValidation.id().equals(uuid), true, false, proxyValidation.authenticated() ? "Login" : ""));
      }

      return List.copyOf(list4);
   }

   private static String describeTokenExpiry(AccountVault.Entry entry3) {
      if (!entry3.token()) {
         return "";
      } else {
         Instant instant = entry3.tokenExpiry();
         return instant != null && instant.isBefore(Instant.now()) ? "Expired" : "Token";
      }
   }

   private List<AccountPopupController.Snapshot3> buildAccountRows() {
      if (this.tab == AccountPopupController.Tab.PROXIES) {
         return buildProxyRows(this.microsoftAccounts.proxies(), this.microsoftAccounts.activeProxyId());
      } else {
         MinecraftClient client2 = MinecraftClient.getInstance();
         return buildSessionRows(client2.getSession(), this.microsoftAccounts.launcher(), this.microsoftAccounts.entries(), this.microsoftAccounts.canReturn(client2));
      }
   }

   private AccountPopupController.View getView() {
      if (this.flag3) {
         return AccountPopupController.View.RESET;
      } else if (this.microsoftAccounts.busy()) {
         return this.microsoftAccounts.code().isBlank() ? AccountPopupController.View.BUSY : AccountPopupController.View.CODE;
      } else if (!this.microsoftAccounts.unlocked()) {
         return AccountPopupController.View.UNAVAILABLE;
      } else {
         return switch (this.tab) {
            case ACCOUNTS -> AccountPopupController.View.LIST;
            case TOKEN -> AccountPopupController.View.TOKEN;
            case PROXIES -> AccountPopupController.View.PROXIES;
            case PROXY_FORM -> AccountPopupController.View.PROXY_FORM;
         };
      }
   }

   private static boolean isListView(AccountPopupController.View view) {
      return view == AccountPopupController.View.LIST || view == AccountPopupController.View.PROXIES;
   }

   private static boolean isFormView(AccountPopupController.View view2) {
      return view2 == AccountPopupController.View.TOKEN || view2 == AccountPopupController.View.PROXY_FORM;
   }

   public static AccountPopupController.Snapshot2 computeLayout(
      int i, int i2, MenuLayout.Rect rect3, int i3, int i4, AccountPopupController.View view3, boolean flag5
   ) {
      int i5 = Math.max(1, Math.min(280, i - 16));
      int i6 = isListView(view3) && flag5 ? 28 : 0;

      int i7 = switch (view3) {
         case LIST, PROXIES -> Math.min(6, Math.max(1, i3)) * 32 + 46 + i6;
         case BUSY -> 94;
         case CODE -> 166;
         case UNAVAILABLE -> 150;
         case RESET -> 124;
         case TOKEN -> 158;
         case PROXY_FORM -> 200;
      };
      int i8 = Math.clamp((long)(rect3.x() + rect3.width() / 2 - i5 / 2), 8, Math.max(8, i - i5 - 8));
      int i9 = rect3.y() + rect3.height() + 4;
      int i10 = isListView(view3) ? 78 + i6 : i7;
      int i11 = i2 - 8 - i9;
      int i12 = rect3.y() - 12;
      int i13 = i11 < i10 && i12 > i11 ? 1 : 0;
      int i14 = i13 != 0 ? i12 : i11;
      int i15 = Math.max(1, Math.min(Math.min(i7, Math.max(i10, i14)), i2 - 16));
      int i16 = i13 != 0 ? rect3.y() - i15 - 4 : i9;
      int i17 = Math.clamp((long)i16, 8, Math.max(8, i2 - i15 - 8));
      int i18 = Math.max(1, (i15 - 46 - i6) / 32);
      return new AccountPopupController.Snapshot2(
         new MenuLayout.Rect(i8, i17, i5, i15),
         new MenuLayout.Rect(i8 + 6, i17 + i15 - 34, i5 - 12, 28),
         i18,
         Math.clamp((long)i4, 0, Math.max(0, i3 - i18)),
         i6
      );
   }

   public static MenuLayout.Rect panelRect(AccountPopupController.Snapshot2 snapshot2, AccountPopupController.View view4, int i19) {
      MenuLayout.Rect rect4 = snapshot2.panel();
      int i20 = view4 == AccountPopupController.View.PROXY_FORM ? 4 : 1;
      int i21 = rect4.y() + (view4 == AccountPopupController.View.TOKEN ? 50 : 26);
      int i22 = snapshot2.footer().y() - 4 - 20;
      int i23 = Math.max(12, Math.min(26, (i22 - i21) / i20));
      return new MenuLayout.Rect(rect4.x() + 10, i21 + i19 * i23, rect4.width() - 20, Math.max(10, Math.min(20, i23 - 4)));
   }

   private AccountPopupController.Snapshot2 layoutFor(AccountPopupController.View view5, int i24) {
      return computeLayout(this.screen.width, this.screen.height, this.rect, i24, this.intValue, view5, !this.statusText(view5).isBlank());
   }

   private static boolean contains(MenuLayout.Rect rect5, double d, double d2) {
      return d >= rect5.x() && d2 >= rect5.y() && d < rect5.x() + rect5.width() && d2 < rect5.y() + rect5.height();
   }

   private String statusText(AccountPopupController.View view6) {
      if (isFormView(view6)) {
         return !this.text.isEmpty() ? this.text : (this.microsoftAccounts.error() ? this.microsoftAccounts.status() : "");
      } else {
         return view6 == AccountPopupController.View.PROXIES && this.microsoftAccounts.status().isBlank() && ProxyRoute.blocked() != null
            ? ProxyRoute.blocked()
            : this.microsoftAccounts.status();
      }
   }

   private boolean hasStatusLine(AccountPopupController.View view7) {
      if (isFormView(view7)) {
         return true;
      } else {
         return view7 == AccountPopupController.View.PROXIES && this.microsoftAccounts.status().isBlank()
            ? ProxyRoute.blocked() != null
            : this.microsoftAccounts.error();
      }
   }

   private static boolean isProxyIndicatorVisible() {
      return ProxyRoute.active() != null || ProxyRoute.blocked() != null;
   }

   private static String proxyStatusLabel() {
      return ProxyRoute.active() != null ? "Proxy: On" : (ProxyRoute.blocked() != null ? "Proxy: Paused" : "Proxy: Off");
   }

   private int maxScroll(AccountPopupController.Snapshot2 snapshot22, int i25, int i26, int i27) {
      for (int i28 = snapshot22.scroll(); i28 < Math.min(i25, snapshot22.scroll() + snapshot22.capacity()); i28++) {
         if (contains(snapshot22.row(i28), i26, i27)) {
            return i28;
         }
      }

      return -1;
   }

   private static List<MenuLayout.Rect> splitColumns(MenuLayout.Rect rect6, int i29) {
      int i30 = (rect6.width() - 4 * (i29 - 1)) / i29;
      ArrayList list5 = new ArrayList();

      for (int i31 = 0; i31 < i29; i31++) {
         list5.add(
            new MenuLayout.Rect(
               rect6.x() + i31 * (i30 + 4), rect6.y(), i31 == i29 - 1 ? rect6.x() + rect6.width() - (rect6.x() + i31 * (i30 + 4)) : i30, rect6.height()
            )
         );
      }

      return list5;
   }

   private List<AccountPopupController.Snapshot> buildFooterButtons(
      AccountPopupController.Snapshot2 snapshot23, AccountPopupController.View view8, List<AccountPopupController.Snapshot3> list6, int i32
   ) {
      ArrayList list7 = new ArrayList();
      MenuLayout.Rect rect7 = snapshot23.footer();
      MenuLayout.Rect rect8 = new MenuLayout.Rect(rect7.x(), rect7.y() - 30, rect7.width(), 24);
      switch (view8) {
         case LIST:
         case PROXIES:
            int i33 = view8 == AccountPopupController.View.PROXIES ? 1 : 0;
            if (i32 >= snapshot23.scroll() && i32 < Math.min(list6.size(), snapshot23.scroll() + snapshot23.capacity())) {
               AccountPopupController.Snapshot3 snapshot3 = list6.get(i32);
               MenuLayout.Rect rect9 = snapshot23.row(i32);
               int i34 = rect9.x() + rect9.width() - 4;
               if (snapshot3.id().equals(this.uUID)) {
                  list7.add(new AccountPopupController.Snapshot(new MenuLayout.Rect(i34 - 124, rect9.y() + 4, 64, 24), "Remove?", () -> {
                     this.uUID = null;
                     if (i33 != 0) {
                        this.microsoftAccounts.removeProxy(this.screen, snapshot3.id());
                     } else {
                        this.microsoftAccounts.remove(this.screen, snapshot3.id());
                     }
                  }, true, false, i32));
                  list7.add(
                     new AccountPopupController.Snapshot(
                        new MenuLayout.Rect(i34 - 56, rect9.y() + 4, 56, 24), "Cancel", () -> this.uUID = null, false, false, i32
                     )
                  );
               } else {
                  if (!snapshot3.current()) {
                     list7.add(
                        new AccountPopupController.Snapshot(
                           new MenuLayout.Rect(i34 - (snapshot3.saved() ? 124 : 56), rect9.y() + 4, 56, 24), i33 != 0 ? "Use" : "Switch", () -> {
                              if (i33 != 0) {
                                 if (snapshot3.id().equals(U_UID)) {
                                    this.microsoftAccounts.proxyOff(this.screen);
                                 } else {
                                    this.microsoftAccounts.useProxy(this.screen, snapshot3.id());
                                 }
                              } else if (snapshot3.launcher()) {
                                 this.microsoftAccounts.returnToLauncher(this.screen);
                              } else {
                                 this.microsoftAccounts.switchTo(this.screen, snapshot3.id());
                              }
                           }, false, false, i32
                        )
                     );
                  }

                  if (snapshot3.saved()) {
                     list7.add(
                        new AccountPopupController.Snapshot(
                           new MenuLayout.Rect(i34 - 64, rect9.y() + 4, 64, 24), "Remove", () -> this.uUID = snapshot3.id(), true, false, i32
                        )
                     );
                  }
               }
            }

            if (i33 != 0) {
               List list15 = splitColumns(rect7, 2);
               list7.add(
                  new AccountPopupController.Snapshot(
                     (MenuLayout.Rect)list15.get(0), "+ Add proxy", () -> this.switchTab(AccountPopupController.Tab.PROXY_FORM), false, false, list6.size()
                  )
               );
               list7.add(
                  new AccountPopupController.Snapshot(
                     (MenuLayout.Rect)list15.get(1), "Back", () -> this.switchTab(AccountPopupController.Tab.ACCOUNTS), false, false, list6.size()
                  )
               );
            } else {
               List list16 = splitColumns(rect7, 3);
               list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list16.get(0), "+ Microsoft", () -> {
                  this.uUID = null;
                  this.microsoftAccounts.add(this.screen);
               }, false, false, list6.size()));
               list7.add(
                  new AccountPopupController.Snapshot(
                     (MenuLayout.Rect)list16.get(1), "+ Token", () -> this.switchTab(AccountPopupController.Tab.TOKEN), false, false, list6.size()
                  )
               );
               list7.add(
                  new AccountPopupController.Snapshot(
                     (MenuLayout.Rect)list16.get(2),
                     proxyStatusLabel(),
                     () -> this.switchTab(AccountPopupController.Tab.PROXIES),
                     false,
                     isProxyIndicatorVisible(),
                     list6.size()
                  )
               );
            }
            break;
         case BUSY:
            list7.add(new AccountPopupController.Snapshot(rect7, "Cancel", () -> this.microsoftAccounts.cancel(this.screen), false, false, 0));
            break;
         case CODE:
            List list12 = splitColumns(rect8, 2);
            list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list12.get(0), "Open Microsoft", this.microsoftAccounts::openBrowser, false, false, 0));
            list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list12.get(1), "Copy code", this.microsoftAccounts::copyCode, false, false, 0));
            list7.add(new AccountPopupController.Snapshot(rect7, "Cancel", () -> this.microsoftAccounts.cancel(this.screen), false, false, 0));
            break;
         case UNAVAILABLE:
            List list11 = splitColumns(rect8, 2);
            list7.add(
               new AccountPopupController.Snapshot((MenuLayout.Rect)list11.get(0), "Retry", () -> this.microsoftAccounts.open(this.screen), false, false, 0)
            );
            if (this.microsoftAccounts.exists()) {
               list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list11.get(1), "Start new list", () -> this.flag3 = true, false, false, 0));
            }

            if (isProxyIndicatorVisible()) {
               List list14 = splitColumns(rect7, 2);
               list7.add(
                  new AccountPopupController.Snapshot(
                     (MenuLayout.Rect)list14.get(0), "Proxy off", () -> this.microsoftAccounts.proxyOff(this.screen), false, false, 0
                  )
               );
               list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list14.get(1), "Close", this::close, false, false, 0));
            } else {
               list7.add(new AccountPopupController.Snapshot(rect7, "Close", this::close, false, false, 0));
            }
            break;
         case RESET:
            List list10 = splitColumns(rect7, 2);
            list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list10.get(0), "Start new list", () -> {
               this.flag3 = false;
               this.microsoftAccounts.archive(this.screen);
            }, true, false, 0));
            list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list10.get(1), "Cancel", () -> this.flag3 = false, false, false, 0));
            break;
         case TOKEN:
            List list9 = splitColumns(rect7, 3);
            list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list9.get(0), "Paste", this::pasteFromClipboard, false, false, 0));
            list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list9.get(1), "Sign in", this::submitToken, false, false, 0));
            list7.add(
               new AccountPopupController.Snapshot(
                  (MenuLayout.Rect)list9.get(2), "Cancel", () -> this.switchTab(AccountPopupController.Tab.ACCOUNTS), false, false, 0
               )
            );
            break;
         case PROXY_FORM:
            List list8 = splitColumns(panelRect(snapshot23, view8, 0), 3);

            for (ProxyValidation.Protocol protocol2 : ProxyValidation.Protocol.values()) {
               list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list8.get(protocol2.ordinal()), protocol2.text, () -> {
                  this.protocol = protocol2;
                  this.text = "";
               }, false, protocol2 == this.protocol, -2));
            }

            List list13 = splitColumns(rect7, 2);
            list7.add(new AccountPopupController.Snapshot((MenuLayout.Rect)list13.get(0), "Save and use", this::saveProxyForm, false, false, 0));
            list7.add(
               new AccountPopupController.Snapshot(
                  (MenuLayout.Rect)list13.get(1), "Cancel", () -> this.switchTab(AccountPopupController.Tab.PROXIES), false, false, 0
               )
            );
      }

      return list7;
   }

   private List<TextInputWidget> rowsForView(AccountPopupController.View view9) {
      return view9 == AccountPopupController.View.TOKEN
         ? List.of(this.textInputWidget)
         : (view9 == AccountPopupController.View.PROXY_FORM ? List.of(this.textInputWidget2, this.textInputWidget3, this.textInputWidget4) : List.of());
   }

   private List<Object> inputRowsForView(AccountPopupController.View view10, List<AccountPopupController.Snapshot> list17) {
      ArrayList list18 = new ArrayList();

      for (AccountPopupController.Snapshot snapshot : list17) {
         if (snapshot.line() == -2) {
            list18.add(snapshot);
         }
      }

      list18.addAll(this.rowsForView(view10));

      for (AccountPopupController.Snapshot snapshot4 : list17) {
         if (snapshot4.line() != -2) {
            list18.add(snapshot4);
         }
      }

      return list18;
   }

   private void layoutRows(AccountPopupController.Snapshot2 snapshot24, AccountPopupController.View view11) {
      List list19 = this.rowsForView(view11);

      for (int i35 = 0; i35 < list19.size(); i35++) {
         MenuLayout.Rect rect10 = panelRect(snapshot24, view11, view11 == AccountPopupController.View.PROXY_FORM ? i35 + 1 : i35);
         ((TextInputWidget)list19.get(i35)).bounds(rect10.x(), rect10.y(), rect10.width());
         ((TextInputWidget)list19.get(i35)).intValue3 = rect10.height();
      }
   }

   private void setRows(List<Object> list20) {
      for (TextInputWidget textInputWidget5 : List.of(this.textInputWidget, this.textInputWidget2, this.textInputWidget3, this.textInputWidget4)) {
         textInputWidget5.y = this.intValue4 >= 0 && this.intValue4 < list20.size() && list20.get(this.intValue4) == textInputWidget5;
      }
   }

   private void switchTab(AccountPopupController.Tab tab2) {
      this.tab = tab2;
      this.uUID = null;
      this.intValue = 0;
      this.intValue2 = 0;
      this.intValue3 = 0;
      this.text = "";
      this.microsoftAccounts.clearMessage();
      if (tab2 == AccountPopupController.Tab.ACCOUNTS || tab2 == AccountPopupController.Tab.PROXIES) {
         this.resetInputs();
      }

      AccountPopupController.View view12 = this.getView();
      if (isFormView(view12)) {
         List list21 = this.inputRowsForView(view12, this.buildFooterButtons(this.layoutFor(view12, 0), view12, List.of(), -1));
         this.intValue4 = list21.indexOf(this.rowsForView(view12).getFirst());
         this.setRows(list21);
      }
   }

   private void resetInputs() {
      for (TextInputWidget textInputWidget6 : List.of(this.textInputWidget, this.textInputWidget2, this.textInputWidget3, this.textInputWidget4)) {
         textInputWidget6.text = "";
         textInputWidget6.reset();
      }

      this.intValue5 = 0;
      this.intValue4 = 0;
      this.text = "";
      this.protocol = ProxyValidation.Protocol.SOCKS5;
   }

   private void submitToken() {
      if (this.getView() == AccountPopupController.View.TOKEN) {
         this.text = "";
         this.microsoftAccounts.addToken(this.screen, this.textInputWidget.text, () -> {
            this.textInputWidget.text = "";
            this.switchTab(AccountPopupController.Tab.ACCOUNTS);
         });
      }
   }

   private void pasteFromClipboard() {
      String text2 = MinecraftClient.getInstance().keyboard.getClipboard();
      this.textInputWidget.text = "";
      this.textInputWidget.y = true;
      this.textInputWidget.setText(text2);
      AccountPopupController.View view13 = this.getView();
      List list22 = this.inputRowsForView(view13, this.buildFooterButtons(this.layoutFor(view13, 0), view13, List.of(), -1));
      this.intValue4 = list22.indexOf(this.textInputWidget);
      this.setRows(list22);
   }

   private void saveProxyForm() {
      if (this.getView() == AccountPopupController.View.PROXY_FORM) {
         ProxyValidation proxyValidation2;
         try {
            proxyValidation2 = ProxyValidation.parse(this.protocol, this.textInputWidget2.text, this.textInputWidget3.text, this.textInputWidget4.text);
         } catch (IllegalArgumentException e) {
            this.text = e.getMessage();
            return;
         }

         this.text = "";
         this.microsoftAccounts.saveProxy(this.screen, proxyValidation2, () -> this.switchTab(AccountPopupController.Tab.PROXIES));
      }
   }

   private void fillProxyForm(String text3) {
      this.text = "";
      int i36 = this.intValue5;
      this.intValue5 = text3.length();
      if (text3.length() - i36 > 1) {
         ProxyValidation.Split split2 = ProxyValidation.split(text3, this.protocol);
         if (split2 != null) {
            this.protocol = split2.type();
            this.textInputWidget2.text = split2.address();
            this.intValue5 = this.textInputWidget2.text.length();
            if (!split2.username().isEmpty() || !split2.password().isEmpty()) {
               this.textInputWidget3.text = split2.username();
               this.textInputWidget4.text = split2.password();
            }
         }
      }
   }

   public void render(DrawContext context, int i37, int i38) {
      if (this.flag) {
         if (!this.microsoftAccounts.busy() && MinecraftClient.getInstance().getSession() != this.session) {
            this.close();
         } else {
            AccountPopupController.View view14 = this.getView();
            List list23 = this.buildAccountRows();
            AccountPopupController.Snapshot2 snapshot25 = this.layoutFor(view14, list23.size());
            this.intValue = snapshot25.scroll();
            if (i37 != this.intValue6 || i38 != this.intValue7) {
               this.flag2 = false;
               this.intValue6 = i37;
               this.intValue7 = i38;
            }

            boolean flag6 = isListView(view14);
            int i39 = !flag6 ? -1 : (this.flag2 ? this.intValue2 : this.maxScroll(snapshot25, list23.size(), i37, i38));
            if (flag6 && this.uUID != null) {
               for (int i40 = 0; i40 < list23.size(); i40++) {
                  if (((AccountPopupController.Snapshot3)list23.get(i40)).id().equals(this.uUID)) {
                     i39 = i40;
                  }
               }
            }

            List<AccountPopupController.Snapshot> list25 = this.buildFooterButtons(snapshot25, view14, list23, i39);
            List list24 = isFormView(view14) ? this.inputRowsForView(view14, list25) : List.of();
            boolean flag7 = LarpClient.getInstance().getProfileManager().getX().flag;
            double d3 = flag7 ? this.animatedValue.value(1.0, 140) : 1.0;
            MenuLayout.Rect rect11 = snapshot25.panel();
            String text4 = this.statusText(view14);
            context.createNewRootLayer();
            GuiDrawing.fillRounded(context, rect11.x(), rect11.y(), rect11.width(), rect11.height(), 5, ColorMath.fade(-99347436, d3));
            GuiDrawing.drawTrackColor(context, rect11.x(), rect11.y(), rect11.width(), rect11.height(), 5, ColorMath.fade(-13290187, d3));
            context.enableScissor(rect11.x(), rect11.y(), rect11.x() + rect11.width(), rect11.y() + rect11.height());

            try {
               if (flag6) {
                  for (int i46 = this.intValue; i46 < Math.min(list23.size(), this.intValue + snapshot25.capacity()); i46++) {
                     AccountPopupController.Snapshot3 snapshot32 = (AccountPopupController.Snapshot3)list23.get(i46);
                     MenuLayout.Rect rect12 = snapshot25.row(i46);
                     int i42 = i46 == i39 ? 1 : 0;
                     int i43 = i46;
                     int i44 = i42 != 0 && list25.stream().anyMatch(arg3 -> arg3.line() == i43) ? 1 : 0;
                     if (i42 != 0) {
                        GuiDrawing.fillRounded(context, rect12.x(), rect12.y(), rect12.width(), rect12.height(), 3, ColorMath.fade(-14342875, d3));
                     }

                     String text5 = snapshot32.current() ? (view14 == AccountPopupController.View.PROXIES ? "Active" : "Current") : snapshot32.note();
                     int i45 = !text5.isEmpty() && i44 == 0 ? TextDrawing.regularWidth(text5) + 18 : 14;
                     if (i44 != 0) {
                        for (AccountPopupController.Snapshot snapshot5 : list25) {
                           if (snapshot5.line() == i46) {
                              i45 = Math.max(i45, rect12.x() + rect12.width() - snapshot5.box().x() + 8);
                           }
                        }
                     }

                     TextDrawing.draw(
                        context,
                        TextDrawing.truncate(snapshot32.name(), rect12.width() - i45),
                        rect12.x() + 8,
                        rect12.y() + 11,
                        ColorMath.fade(snapshot32.current() ? GuiTheme.intValue6 : GuiTheme.intValue7, d3),
                        snapshot32.current() ? TextDrawing.Font.MEDIUM : TextDrawing.Font.REGULAR
                     );
                     if (!text5.isEmpty() && i44 == 0) {
                        TextDrawing.drawText(
                           context,
                           text5,
                           rect12.x() + rect12.width() - 8 - TextDrawing.regularWidth(text5),
                           rect12.y() + 11,
                           ColorMath.fade("Expired".equals(text5) ? -24915 : GuiTheme.intValue10, d3)
                        );
                     }
                  }

                  if (list23.size() > snapshot25.capacity()) {
                     int i47 = snapshot25.capacity() * 32;
                     int i49 = Math.max(8, i47 * snapshot25.capacity() / list23.size());
                     int i50 = (i47 - i49) * this.intValue / (list23.size() - snapshot25.capacity());
                     GuiTextureDrawing.fill(context, rect11.x() + rect11.width() - 3, rect11.y() + 6 + i50, 1, i49, ColorMath.fade(GuiTheme.intValue7, d3));
                  }

                  if (snapshot25.statusHeight() > 0) {
                     drawWrappedText(
                        context,
                        text4,
                        rect11.x() + 10,
                        snapshot25.footer().y() - snapshot25.statusHeight() + 1,
                        rect11.width() - 20,
                        2,
                        this.hasStatusLine(view14) ? -24915 : GuiTheme.intValue10,
                        d3
                     );
                  }

                  GuiTextureDrawing.fill(context, rect11.x() + 6, snapshot25.footer().y() - 3, rect11.width() - 12, 1, ColorMath.fade(-13619152, d3));
               } else if (!isFormView(view14)) {
                  if (view14 == AccountPopupController.View.CODE) {
                     drawWrappedText(context, "Microsoft sign-in", rect11.x() + 10, rect11.y() + 12, rect11.width() - 20, 1, GuiTheme.intValue6, d3);
                     drawWrappedText(context, "microsoft.com/link", rect11.x() + 10, rect11.y() + 30, rect11.width() - 20, 1, GuiTheme.intValue7, d3);
                     TextDrawing.drawCentered(
                        context, this.microsoftAccounts.code(), rect11.x() + rect11.width() / 2, rect11.y() + 49, ColorMath.fade(GuiTheme.intValue6, d3)
                     );
                     drawWrappedText(
                        context, "Approve only the code shown here.", rect11.x() + 10, rect11.y() + 69, rect11.width() - 20, 2, GuiTheme.intValue7, d3
                     );
                  } else if (view14 == AccountPopupController.View.RESET) {
                     drawWrappedText(context, "Start a new saved list?", rect11.x() + 10, rect11.y() + 12, rect11.width() - 20, 1, GuiTheme.intValue6, d3);
                     drawWrappedText(
                        context,
                        "The old encrypted file will be kept for recovery. Add your accounts again.",
                        rect11.x() + 10,
                        rect11.y() + 34,
                        rect11.width() - 20,
                        3,
                        GuiTheme.intValue7,
                        d3
                     );
                  } else {
                     drawWrappedText(
                        context,
                        this.microsoftAccounts.status().isBlank() ? "Loading saved accounts..." : this.microsoftAccounts.status(),
                        rect11.x() + 10,
                        rect11.y() + 12,
                        rect11.width() - 20,
                        Math.max(1, (snapshot25.footer().y() - rect11.y() - (view14 == AccountPopupController.View.UNAVAILABLE ? 46 : 18)) / 10),
                        this.microsoftAccounts.error() ? -24915 : GuiTheme.intValue7,
                        d3
                     );
                  }
               } else {
                  this.layoutRows(snapshot25, view14);
                  int i41 = view14 == AccountPopupController.View.TOKEN ? 1 : 0;
                  drawWrappedText(
                     context,
                     i41 != 0 ? "Sign in with a token" : "Add a proxy for server traffic",
                     rect11.x() + 10,
                     rect11.y() + 10,
                     rect11.width() - 20,
                     1,
                     GuiTheme.intValue6,
                     d3
                  );
                  if (i41 != 0) {
                     drawWrappedText(
                        context,
                        "Paste a Minecraft access token. It is checked with Minecraft and saved encrypted until it expires.",
                        rect11.x() + 10,
                        rect11.y() + 24,
                        rect11.width() - 20,
                        2,
                        GuiTheme.intValue7,
                        d3
                     );
                  }

                  this.setRows(list24);

                  for (TextInputWidget textInputWidget7 : this.rowsForView(view14)) {
                     textInputWidget7.render(context, i37, i38);
                  }

                  if (!text4.isBlank()) {
                     drawWrappedText(
                        context,
                        text4,
                        rect11.x() + 10,
                        snapshot25.footer().y() - 4 - 20,
                        rect11.width() - 20,
                        2,
                        this.hasStatusLine(view14) ? -24915 : GuiTheme.intValue10,
                        d3
                     );
                  }

                  GuiTextureDrawing.fill(context, rect11.x() + 6, snapshot25.footer().y() - 3, rect11.width() - 12, 1, ColorMath.fade(-13619152, d3));
               }

               for (int i48 = 0; i48 < list25.size(); i48++) {
                  AccountPopupController.Snapshot snapshot6 = list25.get(i48);
                  MenuLayout.Rect rect13 = snapshot6.box();
                  int i51 = this.flag2 && this.needsInput(view14, list25, list24, i48) ? 1 : 0;
                  int i52 = !this.flag2 && contains(rect13, i37, i38) ? 1 : 0;
                  if (snapshot6.selected() || i51 != 0 || i52 != 0) {
                     GuiDrawing.fillRounded(
                        context, rect13.x(), rect13.y(), rect13.width(), rect13.height(), 3, ColorMath.fade(snapshot6.selected() ? -13882324 : -13421773, d3)
                     );
                  }

                  if (i51 != 0) {
                     GuiDrawing.drawTrackColor(context, rect13.x(), rect13.y(), rect13.width(), rect13.height(), 3, ColorMath.fade(GuiTheme.intValue7, d3));
                  }

                  int i53 = TextDrawing.regularWidth(snapshot6.label());
                  float f = scaleFactor(i53, rect13.width() - 12);
                  context.getMatrices().pushMatrix();

                  try {
                     context.getMatrices().translate(rect13.x() + (rect13.width() - i53 * f) / 2.0F, rect13.y() + (rect13.height() - 9.0F * f) / 2.0F);
                     context.getMatrices().scale(f, f);
                     TextDrawing.drawText(
                        context,
                        snapshot6.label(),
                        0,
                        0,
                        ColorMath.fade(
                           snapshot6.destructive() ? -24915 : (!snapshot6.selected() && i52 == 0 && i51 == 0 ? GuiTheme.intValue7 : GuiTheme.intValue6), d3
                        )
                     );
                  } finally {
                     context.getMatrices().popMatrix();
                  }
               }
            } finally {
               context.disableScissor();
            }
         }
      }
   }

   private boolean needsInput(AccountPopupController.View view15, List<AccountPopupController.Snapshot> list26, List<Object> list27, int i54) {
      if (!isFormView(view15)) {
         if (!isListView(view15)) {
            return this.intValue3 == i54;
         } else {
            int i55 = list26.get(i54).line();
            int i56 = 0;
            if (i55 != this.intValue2) {
               return false;
            } else {
               for (int i57 = 0; i57 < i54; i57++) {
                  if (list26.get(i57).line() == i55) {
                     i56++;
                  }
               }

               return i56 == this.intValue3;
            }
         }
      } else {
         return this.intValue4 >= 0 && this.intValue4 < list27.size() && list27.get(this.intValue4) == list26.get(i54);
      }
   }

   public static float scaleFactor(int i58, int i59) {
      return Math.min(1.0F, (float)Math.max(1, i59) / Math.max(1, i58));
   }

   private static void drawWrappedText(DrawContext context2, String text6, int i60, int i61, int i62, int i63, int i64, double d4) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      List list28 = client3.textRenderer.wrapLines(TextDrawing.styledFont(text6, TextDrawing.Font.REGULAR), i62);

      for (int i65 = 0; i65 < Math.min(i63, list28.size()); i65++) {
         context2.drawText(client3.textRenderer, (OrderedText)list28.get(i65), i60, i61 + i65 * 10, ColorMath.fade(i64, d4), false);
      }
   }

   public boolean mouseClicked(Click click) {
      if (!this.flag) {
         return false;
      } else {
         AccountPopupController.View view16 = this.getView();
         List list29 = this.buildAccountRows();
         AccountPopupController.Snapshot2 snapshot26 = this.layoutFor(view16, list29.size());
         if (!contains(snapshot26.panel(), click.x(), click.y())) {
            this.close();
            return true;
         } else if (click.button() != 0) {
            return true;
         } else {
            this.flag2 = false;
            boolean flag8 = isListView(view16);
            int i66 = flag8 ? this.maxScroll(snapshot26, list29.size(), (int)click.x(), (int)click.y()) : -1;
            if (flag8 && this.uUID != null) {
               for (int i67 = 0; i67 < list29.size(); i67++) {
                  if (((AccountPopupController.Snapshot3)list29.get(i67)).id().equals(this.uUID)) {
                     i66 = i67;
                  }
               }
            }

            List list30 = this.buildFooterButtons(snapshot26, view16, list29, i66);

            for (AccountPopupController.Snapshot snapshot7 : (Iterable<AccountPopupController.Snapshot>) (Iterable<?>) list30) {
               if (contains(snapshot7.box(), click.x(), click.y())) {
                  snapshot7.action().run();
                  return true;
               }
            }

            if (isFormView(view16)) {
               this.layoutRows(snapshot26, view16);
               List list31 = this.inputRowsForView(view16, list30);

               for (TextInputWidget textInputWidget8 : this.rowsForView(view16)) {
                  if (textInputWidget8.contains(click.x(), click.y())) {
                     this.intValue4 = list31.indexOf(textInputWidget8);
                  }
               }

               this.setRows(list31);
            }

            if (i66 >= 0) {
               this.intValue2 = i66;
               this.intValue3 = 0;
            }

            return true;
         }
      }
   }

   public boolean charTyped(CharInput charInput) {
      if (!this.flag) {
         return false;
      } else {
         for (TextInputWidget textInputWidget9 : this.rowsForView(this.getView())) {
            if (textInputWidget9.y) {
               textInputWidget9.character(charInput.codepoint());
            }
         }

         return true;
      }
   }

   public boolean isInsidePanel(double d5, double d6, double d7) {
      if (!this.flag) {
         return false;
      } else {
         AccountPopupController.View view17 = this.getView();
         List list32 = this.buildAccountRows();
         AccountPopupController.Snapshot2 snapshot27 = this.layoutFor(view17, list32.size());
         if (isListView(view17) && contains(snapshot27.panel(), d5, d6) && d7 != 0.0) {
            this.intValue = Math.clamp((long)(snapshot27.scroll() + (d7 > 0.0 ? -1 : 1)), 0, Math.max(0, list32.size() - snapshot27.capacity()));
            this.uUID = null;
         }

         return true;
      }
   }

   public boolean keyPressed(KeyInput keyInput) {
      if (!this.flag) {
         return false;
      } else {
         int i68 = keyInput.key();
         AccountPopupController.View view18 = this.getView();
         if (i68 == 256) {
            if (this.flag3) {
               this.flag3 = false;
            } else if (this.uUID != null) {
               this.uUID = null;
            } else if (view18 == AccountPopupController.View.TOKEN || view18 == AccountPopupController.View.PROXIES) {
               this.switchTab(AccountPopupController.Tab.ACCOUNTS);
            } else if (view18 == AccountPopupController.View.PROXY_FORM) {
               this.switchTab(AccountPopupController.Tab.PROXIES);
            } else {
               this.close();
            }

            return true;
         } else {
            this.flag2 = true;
            List list33 = this.buildAccountRows();
            AccountPopupController.Snapshot2 snapshot28 = this.layoutFor(view18, list33.size());
            int i69 = (keyInput.modifiers() & 1) != 0 ? 1 : 0;
            int i70 = i68 != 257 && i68 != 335 && i68 != 32 ? 0 : 1;
            if (isListView(view18)) {
               this.intValue2 = Math.clamp((long)this.intValue2, 0, list33.size());
               int i71 = list33.size() + 1;
               int i72 = totalHeight(this.buildFooterButtons(snapshot28, view18, list33, this.intValue2), this.intValue2);
               if (i68 == 264 || i68 == 265) {
                  this.intValue2 = Math.floorMod(this.intValue2 + (i68 == 265 ? -1 : 1), i71);
                  this.intValue3 = 0;
                  this.uUID = null;
               } else if (i68 == 258 && i69 == 0) {
                  if (this.intValue3 < i72 - 1) {
                     this.intValue3++;
                  } else {
                     this.intValue2 = Math.floorMod(this.intValue2 + 1, i71);
                     this.intValue3 = 0;
                     this.uUID = null;
                  }
               } else if (i68 == 258) {
                  if (this.intValue3 > 0) {
                     this.intValue3--;
                  } else {
                     this.intValue2 = Math.floorMod(this.intValue2 - 1, i71);
                     this.uUID = null;
                     this.intValue3 = Math.max(0, totalHeight(this.buildFooterButtons(snapshot28, view18, list33, this.intValue2), this.intValue2) - 1);
                  }
               } else if (i68 == 268) {
                  this.intValue2 = 0;
                  this.intValue3 = 0;
               } else if (i68 == 269) {
                  this.intValue2 = list33.size();
                  this.intValue3 = 0;
               } else if (i68 == 263 || i68 == 262) {
                  this.intValue3 = Math.clamp((long)(this.intValue3 + (i68 == 262 ? 1 : -1)), 0, Math.max(0, i72 - 1));
               }

               if (this.intValue2 < list33.size()) {
                  this.intValue = Math.clamp(
                     this.intValue2 < this.intValue
                        ? this.intValue2
                        : (this.intValue2 >= this.intValue + snapshot28.capacity() ? this.intValue2 - snapshot28.capacity() + 1 : this.intValue),
                     0,
                     Math.max(0, list33.size() - snapshot28.capacity())
                  );
               }

               if (i70 != 0) {
                  snapshot28 = this.layoutFor(view18, list33.size());
                  int i73 = 0;

                  for (AccountPopupController.Snapshot snapshot9 : (Iterable<AccountPopupController.Snapshot>) (Iterable<?>) this.buildFooterButtons(snapshot28, view18, list33, this.intValue2)) {
                     if (snapshot9.line() == this.intValue2 && i73++ == this.intValue3) {
                        snapshot9.action().run();
                        break;
                     }
                  }
               }

               return true;
            } else {
               List list34 = this.buildFooterButtons(snapshot28, view18, list33, -1);
               if (isFormView(view18)) {
                  List list35 = this.inputRowsForView(view18, list34);
                  this.intValue4 = Math.clamp((long)this.intValue4, 0, list35.size() - 1);
                  Object obj = list35.get(this.intValue4);
                  if (i68 == 258) {
                     this.intValue4 = Math.floorMod(this.intValue4 + (i69 != 0 ? -1 : 1), list35.size());
                     this.setRows(list35);
                     return true;
                  } else if (obj instanceof TextInputWidget textInputWidget10) {
                     textInputWidget10.y = true;
                     textInputWidget10.key(i68);
                     return true;
                  } else {
                     if (i68 != 264 && i68 != 262 && i68 != 265 && i68 != 263) {
                        if (i70 != 0 && obj instanceof AccountPopupController.Snapshot snapshot8) {
                           snapshot8.action().run();
                        }
                     } else {
                        this.intValue4 = Math.floorMod(this.intValue4 + (i68 != 265 && i68 != 263 ? 1 : -1), list35.size());
                        this.setRows(list35);
                     }

                     return true;
                  }
               } else {
                  if (i68 == 258 || i68 == 264 || i68 == 265) {
                     this.intValue3 = Math.floorMod(this.intValue3 + (i68 != 265 && i69 == 0 ? 1 : -1), Math.max(1, list34.size()));
                  }

                  if (i70 != 0 && this.intValue3 >= 0 && this.intValue3 < list34.size()) {
                     ((AccountPopupController.Snapshot)list34.get(this.intValue3)).action().run();
                  }

                  return true;
               }
            }
         }
      }
   }

   private static int totalHeight(List<AccountPopupController.Snapshot> list36, int i74) {
      int i75 = 0;

      for (AccountPopupController.Snapshot snapshot10 : list36) {
         if (snapshot10.line() == i74) {
            i75++;
         }
      }

      return i75;
   }

   private record Snapshot(MenuLayout.Rect box, String label, Runnable action, boolean destructive, boolean selected, int line) {
   }

   public record Snapshot2(MenuLayout.Rect panel, MenuLayout.Rect footer, int capacity, int scroll, int statusHeight) {
      public MenuLayout.Rect row(int i76) {
         return new MenuLayout.Rect(this.panel.x() + 6, this.panel.y() + 6 + (i76 - this.scroll) * 32, this.panel.width() - 12, 32);
      }
   }

   public record Snapshot3(UUID id, String name, boolean current, boolean saved, boolean launcher, String note) {
   }

   private static enum Tab {
      ACCOUNTS,
      TOKEN,
      PROXIES,
      PROXY_FORM;
   }

   public static enum View {
      LIST,
      BUSY,
      CODE,
      UNAVAILABLE,
      RESET,
      TOKEN,
      PROXIES,
      PROXY_FORM;
   }
}
