import { defineConfig, loadEnv } from 'vite';

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  const proxy = { '/api': { target: env.CUT_API_TARGET || 'http://localhost:8082' } };
  return { server: { proxy }, preview: { proxy } };
});

