# ===== 构建阶段 =====
FROM node:20-alpine AS build
WORKDIR /build
COPY package.json .
RUN npm install --registry=https://registry.npmmirror.com
COPY . .
RUN npm run build

# ===== 运行阶段：nginx 托管静态文件并反代 /api =====
FROM nginx:alpine
COPY --from=build /build/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
