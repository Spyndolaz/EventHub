import { fileURLToPath, URL } from 'node:url'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  const env = { ...loadEnv(mode, process.cwd(), ''), ...process.env }
  const proxyTarget = env.VITE_API_PROXY_TARGET || 'http://127.0.0.1:8080'
  const base = env.VITE_BASE_PATH || '/'

  const proxy = {
    '/api': {
      target: proxyTarget,
      changeOrigin: true
    }
  }

  return {
    base,
    plugins: [vue()],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },
    server: {
      host: env.VITE_HOST || true,
      port: Number(env.VITE_PORT || 5173),
      strictPort: false,
      allowedHosts: true,
      proxy
    },
    preview: {
      host: env.VITE_HOST || true,
      port: Number(env.VITE_PREVIEW_PORT || 4173),
      strictPort: false,
      allowedHosts: true,
      proxy
    }
  }
})
