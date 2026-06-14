# ---- Stage 1: Build ----
FROM node:20-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .

# Build arg for API base URL — set in Railway
ARG VITE_API_BASE
ENV VITE_API_BASE=${VITE_API_BASE}

RUN npm run build

# ---- Stage 2: Serve ----
FROM nginx:alpine
WORKDIR /usr/share/nginx/html

# Remove default nginx page
RUN rm -rf ./*

# Copy built frontend
COPY --from=build /app/dist .

# Copy nginx config template
COPY nginx.conf /etc/nginx/templates/default.conf.template

# Railway sets PORT env var
EXPOSE ${PORT:-3000}

# nginx uses envsubst to replace ${PORT} in config
CMD ["nginx", "-g", "daemon off;"]
