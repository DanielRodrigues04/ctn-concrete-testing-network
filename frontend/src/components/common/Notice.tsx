import type { ReactNode } from "react";

export function Notice({
  children,
  tone = "success",
}: {
  children: ReactNode;
  tone?: "success" | "error";
}) {
  return <div className={`notice notice-${tone}`}>{children}</div>;
}
