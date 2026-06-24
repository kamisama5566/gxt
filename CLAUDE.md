# Guangxi Travel

Full-stack travel management application using a Spring Boot backend and a
Vue 3 frontend, with MyBatis and MySQL.

## Skills

This project uses the following Claude Code skills:

- `amap-skill` - Amap API and JavaScript SDK integration
- `design-taste-frontend` - Frontend design system guidance
- `ui-ux-pro-max` - Vue 3 and Element Plus UI/UX guidance

## Quick Reference

- **Backend**: `backend/` - Spring Boot on Java 17+
- **Frontend**: `frontend/` - Vue 3, Vite, and Element Plus
- **Database**: MySQL 8 (`guangxi_travel`), with SQL files in `database/`
- **External APIs**: Amap, QWeather, DashScope, and Aliyun OSS

## Important Rules

- Controllers use `@CrossOrigin(origins = "*")` for development convenience.
- External API keys belong in `application.properties`; never hardcode them in source.
- The service layer returns `Map<String, Object>` for Amap results and converts
  them to entities in business services.
- The frontend loads AMap JavaScript SDK v2.0 globally from `frontend/index.html`.
- Smart fallbacks use Amap API, then AI recommendations, then local mock data.
