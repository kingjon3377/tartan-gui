package lovelace.tartan.gui;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.KeyStroke;
import javax.swing.text.JTextComponent;
import javax.swing.undo.UndoManager;

/** Keyboard undo and redo, with a separate history for each editable text box. */
final class TextUndo {
	private TextUndo() {
	}

	static <T extends JTextComponent> T install(final T field) {
		final UndoManager history = new UndoManager();
		field.getDocument().addUndoableEditListener(history);
		field.putClientProperty(TextUndo.class, history);

		final boolean onMac = TartanMenu.isOnMac();
		final int shortcut = onMac ? InputEvent.META_DOWN_MASK
				: InputEvent.CTRL_DOWN_MASK;
		final InputMap keys = field.getInputMap();
		keys.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, shortcut), "undo");
		keys.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z,
				shortcut | InputEvent.SHIFT_DOWN_MASK), "redo");
		if (!onMac) {
			keys.put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, shortcut), "redo");
		}

		field.getActionMap().put("undo", new AbstractAction() {
			@Override
			public void actionPerformed(final ActionEvent event) {
				if (field.isEnabled() && field.isEditable() && history.canUndo()) {
					history.undo();
				}
			}
		});
		field.getActionMap().put("redo", new AbstractAction() {
			@Override
			public void actionPerformed(final ActionEvent event) {
				if (field.isEnabled() && field.isEditable() && history.canRedo()) {
					history.redo();
				}
			}
		});
		return field;
	}

	/** Loading a new record or reverting an edit starts a new history. */
	static void reset(final JTextComponent field, final String text) {
		field.setText(text);
		discardHistory(field);
	}

	static void discardHistory(final JTextComponent field) {
		((UndoManager) field.getClientProperty(TextUndo.class)).discardAllEdits();
	}
}
