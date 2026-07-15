import { useState, type ReactNode } from "react";
import { NavLink } from "react-router-dom";

const links = [
  { to: "/", label: "Lançamento" },
  { to: "/pesquisa", label: "Pesquisa" },
  { to: "/relatorios", label: "Relatórios" },
  { to: "/configuracoes/parametros-resistencia", label: "Configurações" },
];

export function AppShell({ children }: { children: ReactNode }) {
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <div className="app">
      <header>
        <div className="brand">
          <span className="brand-mark">CTN</span>
          <span>
            Concrete Testing Network
            <small>Controle tecnológico</small>
          </span>
        </div>
        <button
          className="menu"
          onClick={() => setMenuOpen((open) => !open)}
          aria-label="Abrir menu"
        >
          ☰
        </button>
        <nav className={menuOpen ? "open" : ""}>
          {links.map((link) => (
            <NavLink
              key={link.to}
              to={link.to}
              end={link.to === "/"}
              onClick={() => setMenuOpen(false)}
            >
              {link.label}
            </NavLink>
          ))}
        </nav>
      </header>
      <main>{children}</main>
      <footer>
        CTN · Dados de engenharia recalculados e validados pelo servidor
      </footer>
    </div>
  );
}
