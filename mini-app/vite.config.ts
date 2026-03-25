import { defineConfig } from "vite";
import defineUniAppPlugin from "@dcloudio/uni-h5-vite";

export default defineConfig({
  plugins: [defineUniAppPlugin()],
  server: {
    port: 5174,
    proxy: {
      "/api": {
        target: "http://localhost:8080",
        changeOrigin: true
      }
    }
  }
});
