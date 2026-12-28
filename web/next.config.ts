import type { NextConfig } from "next";

// Endereço da API Java. No seu PC é o localhost:8080; em produção vem da
// variável de ambiente API_URL.
const apiUrl = process.env.API_URL ?? "http://localhost:8080";

const nextConfig: NextConfig = {
  cacheComponents: true,
  partialPrefetching: true,
  poweredByHeader: false,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },

  // O navegador sempre fala com o próprio site (/api/...), e o Next.js
  // repassa para a API Java. Vantagens: os cookies de login ficam no
  // domínio do site (sem dor de cabeça com CORS) e o endereço real da API
  // nunca aparece para o usuário.
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${apiUrl}/api/:path*` }];
  },

  // Cabeçalhos de segurança em todas as páginas.
  async headers() {
    return [
      {
        source: "/:path*",
        headers: [
          { key: "X-Frame-Options", value: "DENY" },
          { key: "Content-Security-Policy", value: "frame-ancestors 'none'" },
          { key: "X-Content-Type-Options", value: "nosniff" },
          { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
          { key: "Permissions-Policy", value: "camera=(), microphone=(), geolocation=()" },
        ],
      },
    ];
  },
};

export default nextConfig;
