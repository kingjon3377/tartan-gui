package lovelace.tartan.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.DefaultKeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import lovelace.tartan.model.Figure;
import lovelace.tartan.model.NamedFigure;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class DanceElementEditorTest {
	@Test
	public void tabKeepsTheNamedFigureEditorOpen() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			final Figure movement = new Figure("Original movement", "8");
			final JTable table = directionsTable(new NamedFigure(movement));
			assertTrue(table.editCellAt(0, 0));
			final List<JTextField> fields = new ArrayList<>();
			collectTextFields((Container) table.getEditorComponent(), fields);
			assertEquals(2, fields.size());

			final JTextField bars = fields.get(0);
			final JTextField description = fields.get(1);
			bars.setText("12");
			description.setText("Edited movement");

			dispatchTab(table, bars, 0);
			assertTrue("Tab should move between editor controls without closing the table cell",
					table.isEditing());
			dispatchTab(table, description, InputEvent.SHIFT_DOWN_MASK);
			assertTrue("Shift+Tab should also keep the table cell open", table.isEditing());
			assertEquals("Original movement", movement.getDescription());

			description.postActionEvent();
			assertEquals("12", movement.getBars());
			assertEquals("Edited movement", movement.getDescription());
		});
	}

	@Test
	public void shiftTabKeepsTheSingleFigureEditorOpen() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			final Figure figure = new Figure("Original movement", "8");
			final JTable table = directionsTable(figure);
			assertTrue(table.editCellAt(0, 0));
			final List<JTextField> fields = new ArrayList<>();
			collectTextFields((Container) table.getEditorComponent(), fields);
			assertEquals(2, fields.size());

			final JTextField description = fields.get(1);
			description.setText("Edited movement");
			dispatchTab(table, description, InputEvent.SHIFT_DOWN_MASK);
			assertTrue("Shift+Tab should move back within the cell editor", table.isEditing());
			assertEquals("Original movement", figure.getDescription());

			description.postActionEvent();
			assertFalse("Enter should still apply and close a single figure", table.isEditing());
			assertEquals("Edited movement", figure.getDescription());
		});
	}

	@Test
	public void tabStillMovesToTheNextCellWhenNotEditing() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			final JTable table = directionsTable(new Figure("First movement", "8"));
			table.changeSelection(0, 0, false, false);
			dispatchTab(table, table, 0);
			assertEquals(1, table.getSelectedRow());
			assertFalse(table.isEditing());
		});
	}

	private static JTable directionsTable(final Object value) {
		final JTable table = new JTable(
				new Object[][]{{value}, {new Figure("Second movement", "8")}},
				new String[]{"Directions"});
		table.setDefaultEditor(Object.class, new DanceElementEditor());
		return table;
	}

	private static void collectTextFields(final Container root, final List<JTextField> fields) {
		for (final Component component : root.getComponents()) {
			if (component instanceof final JTextField field) {
				fields.add(field);
			} else if (component instanceof final Container child) {
				collectTextFields(child, fields);
			}
		}
	}

	// Dispatch in Swing's normal order without requiring an on-screen focus owner in CI.
	private static void dispatchTab(final JTable table, final Component focused,
	                                final int modifiers) {
		final KeyEvent event = new KeyEvent(focused, KeyEvent.KEY_PRESSED, 0,
				modifiers, KeyEvent.VK_TAB, '\t');
		new DefaultKeyboardFocusManager().processKeyEvent(focused, event);
		if (!event.isConsumed()) {
			final KeyStroke stroke = KeyStroke.getKeyStrokeForEvent(event);
			final Object binding = table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
					.get(stroke);
			final Action action = table.getActionMap().get(binding);
			if (action != null) {
				action.actionPerformed(new ActionEvent(table, ActionEvent.ACTION_PERFORMED,
						binding.toString()));
			}
		}
	}
}
