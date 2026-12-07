package com.larpclient;

import com.larpclient.module.Module;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

public final class ArrayListLayout {
   private Module[] modules = new Module[0];
   private boolean[] booleans = new boolean[0];
   private Object lock;
   private int intValue;
   private int intValue2;
   private List<ArrayListLayout.Entry> entrys = List.of();

   public List<ArrayListLayout.Entry> layout(List<Module> list, Object obj, int i, int i2, ToIntFunction<String> toIntFunction) {
      int i3 = this.lock == obj && this.intValue == i && this.intValue2 == i2 && this.modules.length == list.size() ? 0 : 1;
      if (i3 == 0) {
         for (int i4 = 0; i4 < this.modules.length; i4++) {
            Module module2 = list.get(i4);
            if (this.modules[i4] != module2 || this.booleans[i4] != module2.isEnabled()) {
               i3 = 1;
               break;
            }
         }
      }

      if (i3 == 0) {
         return this.entrys;
      } else {
         Module[] modules2 = list.toArray(Module[]::new);
         boolean[] flags = new boolean[modules2.length];
         ArrayList list2 = new ArrayList();

         for (int i5 = 0; i5 < modules2.length; i5++) {
            Module module3 = modules2[i5];
            flags[i5] = module3.isEnabled();
            if (flags[i5]) {
               list2.add(new ArrayListLayout.Entry(module3.getDisplayName(), toIntFunction.applyAsInt(module3.getDisplayName())));
            }
         }

         list2.sort(Comparator.comparingInt(ArrayListLayout.Entry::width).reversed().thenComparing(ArrayListLayout.Entry::name));
         this.entrys = List.copyOf(list2);
         this.modules = modules2;
         this.booleans = flags;
         this.lock = obj;
         this.intValue = i;
         this.intValue2 = i2;
         return this.entrys;
      }
   }

   public record Entry(String name, int width) {
   }
}
