import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import { resolve } from 'path';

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
          '/api': 'http://localhost:8080'
        }
      }
})
