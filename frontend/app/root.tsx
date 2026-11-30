import {
  Links,
  Meta,
  Outlet,
  Scripts,
  ScrollRestoration,
  isRouteErrorResponse,
  useRouteError,
} from "react-router";

import "bootstrap/dist/css/bootstrap.min.css";
import "./app.css";

import { Button } from "react-bootstrap";
import { extractErrorStatus } from "~/services/http-service";
import Header from "~/components/header";
import Footer from "~/components/footer";

export function Layout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="es">
      <head>
        <meta charSet="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1" />
        <Meta />
        <Links />
        <link rel="icon" href="/favicon.ico" />
        <title>PCMod</title>
      </head>
      <body>
        {children}
        <ScrollRestoration />
        <Scripts />
      </body>
    </html>
  );
}

export default function App() {
  return <Outlet />;
}

export function ErrorBoundary() {
  const error = useRouteError();

  let status = extractErrorStatus(error);
  let message = "Error inesperado del servidor.";

  if (isRouteErrorResponse(error) && error.statusText) {
    message = error.statusText;
  } else if (error instanceof Error && error.message) {
    message = error.message;
  }

  switch (status) {
    case 400:
      message = "Ha fallado la petición. Por favor, revise los datos introducidos.";
      break;
    case 401:
      message = "Debe iniciar sesión para ver esta página.";
      break;
    case 403:
      message = "No tiene permiso para ver esta página.";
      break;
    case 404:
      message = "No se ha encontrado la página que está buscando.";
      break;
    case 500:
      message = "Error inesperado del servidor.";
      break;
  }

  return (
    <>
      <Header />
      <div className="error-container">
        <h1 className="error-code">Error {status}</h1>
        <p className="error-message">{message}</p>
        <Button onClick={() => window.history.back()} className="pcmod-button">
          Volver a la página anterior
        </Button>
      </div>
      <Footer />
    </>
  );
}