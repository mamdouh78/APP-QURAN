import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  base: './',
  plugins: [react()],
  server: {
    port: 3000,
    host: true,
  },
  build: {
    chunkSizeWarningLimit: 1800,
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (id.includes('node_modules')) {
            return 'vendor';
          }
          if (id.includes('mutashabihatCatalog')) {
            return 'mutashabihat-data';
          }
          if (id.includes('androidProjectFiles')) {
            return 'android-code-data';
          }
        },
      },
    },
  },
});
