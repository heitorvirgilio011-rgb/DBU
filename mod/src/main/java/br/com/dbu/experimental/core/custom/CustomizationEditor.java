package br.com.dbu.experimental.core.custom;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import java.util.function.UnaryOperator;

/** Estado da tela de edição: mexe só no rascunho até confirmar. Uso em uma única thread. */
public final class CustomizationEditor {
    public static final int MAX_UNDO = 50;
    public record EditResult(boolean ok, String message) {}

    private final Deque<Customization> history = new ArrayDeque<>();
    private Customization saved, draft;

    public CustomizationEditor(Customization saved) {
        Checks.present(saved);
        this.saved = saved;
        this.draft = saved;
    }
    public Customization saved() { return saved; }
    public Customization draft() { return draft; }
    public boolean hasChanges() { return !draft.equals(saved); }
    public boolean canUndo() { return !history.isEmpty(); }

    /** Valor inválido é recusado e o rascunho fica como estava. */
    public EditResult edit(UnaryOperator<Customization> change) {
        Customization next;
        try {
            next = change.apply(draft);
            Checks.present(next);
        } catch (IllegalArgumentException ex) {
            return new EditResult(false, ex.getMessage());
        }
        if (!next.equals(draft)) {
            if (history.size() == MAX_UNDO) history.removeLast();
            history.push(draft);
            draft = next;
        }
        return new EditResult(true, "Rascunho atualizado.");
    }
    /** Volta uma alteração, mesmo depois de confirmar; nesse caso é preciso confirmar de novo. */
    public boolean undo() {
        if (history.isEmpty()) return false;
        draft = history.pop();
        return true;
    }
    /** Volta as abas pedidas ao padrão, ainda no rascunho. Pode ser desfeito. */
    public void restoreDefaults(Set<Section> sections) { edit(c -> c.withSections(Customization.DEFAULT, sections)); }
    /** Joga fora o rascunho. Pode ser desfeito. */
    public void discard() { edit(c -> saved); }
    /** Confirma localmente. Em rede, envie draft() e use serverSaved quando o servidor responder. */
    public Customization confirm() {
        saved = draft;
        return saved;
    }
    /** Recebe o que o servidor gravou, sem apagar alterações feitas durante a espera. */
    public void serverSaved(Customization confirmed) {
        Checks.present(confirmed);
        boolean pending = hasChanges();
        saved = confirmed;
        if (!pending) draft = confirmed;
    }
}
