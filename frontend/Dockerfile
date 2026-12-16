# 1단계: 빌드 (node) — dist 폴더만 다음 단계로 넘긴다
FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
# true 면 로그인 화면에 시연 계정을 보여준다. Vite 환경변수는 실행이 아니라 빌드할 때 박힌다
ARG VITE_DEMO=false
ENV VITE_DEMO=$VITE_DEMO
RUN npm run build

# 2단계: 실행 (nginx) — 빌드 결과만 담아서 이미지가 작다
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
