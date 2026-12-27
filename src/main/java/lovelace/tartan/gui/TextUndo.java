package lovelace.tartan.gui;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.text.JTextComponent;
import javax.swing.undo.UndoManager;

final class TextUndo {
	private TextUndo() {
	}

	static void startEditing(final JTextComponent... fields) {
		for (final JTextComponent field : fields) {
			if (field.getClientProperty(TextUndo.class) instanceof UndoManager history) {
				history.discardAllEdits();
			} else {
				install(field);
			}
		}
	}

	private static void install(final JTextComponent field) {
		final UndoManager history = new UndoManager();
		field.putClientProperty(TextUndo.class, history);
		field.getDocument().addUndoableEditListener(history);
		final int shortcut = TartanMenu.isOnMac() ? InputEvent.META_DOWN_MASK
				: InputEvent.CTRL_DOWN_MASK;
		field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, shortcut), "undo");
		field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z,
				shortcut | InputEvent.SHIFT_DOWN_MASK), "redo");
		if (shortcut == InputEvent.CTRL_DOWN_MASK) {
			field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, shortcut), "redo");
		}
		field.getActionMap().put("undo", new AbstractAction() {
			@Override
			public void actionPerformed(final ActionEvent event) {
				if (field.isEditable() && history.canUndo()) {
					history.undo();
				}
			}
		});
		field.getActionMap().put("redo", new AbstractAction() {
			@Override
			public void actionPerformed(final ActionEvent event) {
				if (field.isEditable() && history.canRedo()) {
					history.redo();
				}
			}
		});
	}
}
