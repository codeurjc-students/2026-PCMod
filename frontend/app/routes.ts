import { type RouteConfig, layout, route } from "@react-router/dev/routes";

export default [
  layout("routes/home.tsx", [
    route("/", "routes/index.tsx"),
    route("/login", "routes/login.tsx"),
    route("/register", "routes/register.tsx"),
    route("/me", "routes/profile.tsx"),
    route("/components", "routes/components.tsx"),
    route("/components/:id", "routes/detail-component.tsx"),
    route("/components/create", "routes/components-create.tsx"),
    route("/components/:id/update", "routes/components-update.tsx"),
    route("/orders/:id", "routes/detail-order.tsx"),
    route("/cart", "routes/cart.tsx"),
    route("/admin", "routes/admin-dashboard.tsx"),
  ]),
] satisfies RouteConfig;
