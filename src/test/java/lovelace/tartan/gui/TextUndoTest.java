package lovelace.tartan.gui;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.Action;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

public class TextUndoTest {
	private static final int SHORTCUT = TartanMenu.isOnMac()
			? InputEvent.META_DOWN_MASK : InputEvent.CTRL_DOWN_MASK;

	private static void press(final JTextComponent field, final int key,
	                          final int modifiers) {
		final KeyStroke stroke = KeyStroke.getKeyStroke(key, modifiers);
		final Object binding = field.getInputMap().get(stroke);
		assertNotNull(stroke.toString(), binding);
		final Action action = field.getActionMap().get(binding);
		assertNotNull(action);
		action.actionPerformed(new ActionEvent(field, ActionEvent.ACTION_PERFORMED,
				binding.toString()));
	}

	@Test
	public void independentHistories() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			final JTextField title = TextUndo.install(new JTextField("Ball"));
			final JTextArea times = TextUndo.install(new JTextArea());
			title.setCaretPosition(4);
			title.replaceSelection("l");
			times.append("Dinner\nDance");
			press(title, KeyEvent.VK_Z, SHORTCUT);
			assertThat(title.getText(), is("Ball"));
			assertThat(times.getText(), is("Dinner\nDance"));
			press(times, KeyEvent.VK_Z, SHORTCUT);
			assertThat(times.getText(), is(""));
			press(times, KeyEvent.VK_Z, SHORTCUT | InputEvent.SHIFT_DOWN_MASK);
			assertThat(times.getText(), is("Dinner\nDance"));
			if (!TartanMenu.isOnMac()) {
				press(title, KeyEvent.VK_Y, SHORTCUT);
				assertThat(title.getText(), is("Balll"));
			}
		});
	}

	@Test
	public void emptyHistoryAndReadOnlyFieldsAreSafe() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			final JTextField field = TextUndo.install(new JTextField("Dance"));
			press(field, KeyEvent.VK_Z, SHORTCUT);
			press(field, KeyEvent.VK_Z, SHORTCUT | InputEvent.SHIFT_DOWN_MASK);
			assertThat(field.getText(), is("Dance"));

			field.setCaretPosition(5);
			field.replaceSelection("s");
			field.setEditable(false);
			press(field, KeyEvent.VK_Z, SHORTCUT);
			assertThat(field.getText(), is("Dances"));
			field.setEditable(true);
			press(field, KeyEvent.VK_Z, SHORTCUT);
			field.setEnabled(false);
			press(field, KeyEvent.VK_Z, SHORTCUT | InputEvent.SHIFT_DOWN_MASK);
			assertThat(field.getText(), is("Dance"));
		});
	}

	@Test
	public void loadingNewTextStartsFreshHistory() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			final JTextArea times = TextUndo.install(new JTextArea("Dinner"));
			times.append(" at 6");
			TextUndo.reset(times, "Tea");
			times.append(" at 4");
			press(times, KeyEvent.VK_Z, SHORTCUT);
			assertThat(times.getText(), is("Tea"));
			press(times, KeyEvent.VK_Z, SHORTCUT);
			assertThat(times.getText(), is("Tea"));
			press(times, KeyEvent.VK_Z, SHORTCUT | InputEvent.SHIFT_DOWN_MASK);
			assertThat(times.getText(), is("Tea at 4"));
		});
	}

	@Test
	public void switchingCellsClearsUndoAndRedo() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			final DanceElementEditor editor = new DanceElementEditor();
			final JTable table = new JTable(2, 1);
			final JTextField field = (JTextField) editor.getTableCellEditorComponent(
					table, "Dinner", true, 0, 0);
			field.replaceSelection("a");
			field.replaceSelection("b");
			press(field, KeyEvent.VK_Z, SHORTCUT);
			final JTextField next = (JTextField) editor.getTableCellEditorComponent(
					table, "Tea", true, 1, 0);
			press(next, KeyEvent.VK_Z, SHORTCUT);
			assertThat(next.getText(), is("Tea"));
			press(next, KeyEvent.VK_Z, SHORTCUT | InputEvent.SHIFT_DOWN_MASK);
			assertThat(next.getText(), is("Tea"));
		});
	}
}
