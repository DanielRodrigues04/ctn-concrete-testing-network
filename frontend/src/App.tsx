import { Navigate, Route, Routes } from "react-router-dom";
import { AppShell } from "./components/layout/AppShell";
import { LaunchPage } from "./pages/LaunchPage";
import { SearchPage } from "./pages/SearchPage";
import { ReportsPage } from "./pages/ReportsPage";
import { ResistanceParametersPage } from "./pages/ResistanceParametersPage";

export default function App() {
  return (
    <AppShell>
      <Routes>
        <Route path="/" element={<LaunchPage />} />
        <Route path="/pesquisa" element={<SearchPage />} />
        <Route path="/relatorios" element={<ReportsPage />} />
        <Route
          path="/configuracoes/parametros-resistencia"
          element={<ResistanceParametersPage />}
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AppShell>
  );
}
