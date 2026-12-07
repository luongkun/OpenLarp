package com.larpclient;

import java.io.IOException;

public interface SkyRenderer extends AutoCloseable {
   void render(SkyRenderContext var1) throws IOException;

   void reload();

   @Override
   void close();
}
