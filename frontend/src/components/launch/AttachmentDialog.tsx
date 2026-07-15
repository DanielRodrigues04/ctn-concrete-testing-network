type AttachmentDialogProps = {
  file: File | null;
  fileName?: string;
  onClose: () => void;
};

export function AttachmentDialog({
  file,
  fileName,
  onClose,
}: AttachmentDialogProps) {
  const previewUrl = file ? URL.createObjectURL(file) : "";
  const isImage = file?.type.startsWith("image/") ?? false;

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <section
        className="attachment-dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="attachment-dialog-title"
        onClick={(event) => event.stopPropagation()}
      >
        <div className="dialog-heading">
          <div>
            <p className="eyebrow">DOCUMENTO DA NOTA FISCAL</p>
            <h2 id="attachment-dialog-title">Anexo selecionado</h2>
          </div>
          <button
            type="button"
            className="dialog-close"
            aria-label="Fechar visualização do anexo"
            onClick={onClose}
          >
            ×
          </button>
        </div>
        <div className="attachment-detail">
          <span className="attachment-icon">📎</span>
          <div>
            <strong>{fileName || "Nenhum arquivo selecionado"}</strong>
            <p className="muted">
              {file
                ? "Arquivo disponível nesta edição."
                : "Selecione um arquivo para visualizar."}
            </p>
          </div>
        </div>
        {isImage && previewUrl && (
          <img
            className="attachment-preview"
            src={previewUrl}
            alt="Prévia da nota fiscal"
          />
        )}
        {file && !isImage && (
          <a
            className="secondary-button"
            href={previewUrl}
            target="_blank"
            rel="noreferrer"
          >
            Abrir documento
          </a>
        )}
      </section>
    </div>
  );
}
