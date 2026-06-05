# 阶段1: Node 构建
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
# 通过环境变量设置 base path，Docker 部署时传入
ARG VITE_BASE_PATH=/
ENV VITE_BASE_PATH=$VITE_BASE_PATH
RUN npm run build

# 阶段2: Nginx 提供静态文件
FROM nginx:alpine
# 将构建产物放到对应 base path 目录下
ARG VITE_BASE_PATH=/
# 去掉首尾斜杠方便处理
RUN mkdir -p /usr/share/nginx/html
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
