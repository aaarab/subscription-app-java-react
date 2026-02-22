import { defineConfig } from 'vitest/config'
import react from '@vitejs/plugin-react'
import { resolve } from 'path';
import path from 'path';

// https://vite.dev/config/
export default defineConfig({
  root: resolve(__dirname, 'src/main/webapp'),
  plugins: [
    react({
      babel: {
        plugins: [['babel-plugin-react-compiler']],
      },
    }),
  ],
  build: {
    // Tell Vite where to put the compiled files so Java can serve them
    outDir: resolve(__dirname, 'target/classes/static'),
    emptyOutDir: true,
  },
  server: {
      proxy: {
        '/api': 'http://localhost:8080',
        '/oauth2': 'http://localhost:8080',
      }
  },
  resolve: {
    alias: {
      'app': path.resolve(__dirname, 'src/main/webapp/app'),
    },
  },
  envDir: './',
  envPrefix: 'VITE_',
  test: {
    globals: true, // This allows using 'describe', 'it', 'expect' without importing them
    environment: 'jsdom', 
    include: ['app/**/*.spec.tsx'], 
    setupFiles: resolve(__dirname, 'src/main/webapp/app/setup-tests.ts')
  },
})
