package student;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;


/**
 * The View component of the MVC pattern for the BGArena Planner GUI.
 *
 * <p>This class is responsible solely for rendering the user interface and
 * forwarding raw user-interaction events (button clicks, key presses, mouse
 * events) to the {@link GUIController}. It holds <em>no</em> application
 * logic; every decision is delegated to the controller.</p>
 *
 * <p>Layout overview:
 * <ul>
 *   <li><strong>Top panel</strong> – filter bar (column combo, operator combo,
 *       value field, ascending/descending toggles, Apply and Reset buttons).</li>
 *   <li><strong>Center panel</strong> – split horizontally between a results
 *       table (left) and the user's curated game list (right).</li>
 *   <li><strong>Bottom panel</strong> – Add / Remove / Clear controls and a
 *       status label.</li>
 * </ul>
 * </p>
 *
 * <p>All Swing operations are expected to be called on the
 * Event Dispatch Thread (EDT).</p>
 */
public class GUIView extends JFrame {

    /** The controller that handles all user-interaction events. */
    private GUIController controller;

    // -----------------------------------------------------------------------
    // Filter panel widgets
    // -----------------------------------------------------------------------

    /** Text field that holds the right-hand value of the filter expression. */
    private JTextField filterField;
    private JComboBox<String> sortCombo;
    private JToggleButton ascBtn;
    private JToggleButton descBtn;
    private JButton applyBtn;
    private JButton resetBtn;
    private JComboBox<String> operatorCombo;

    /** Table that displays the filtered/sorted board-game results. */
    private JTable table;
    /** Mutable model backing {@link #table}. */
    private DefaultTableModel tableModel;

    // -----------------------------------------------------------------------
    // My List panel
    // -----------------------------------------------------------------------

    /** Visual list that shows the games the user has added to their list. */
    private JList<String> myList;
    /** Mutable model backing {@link #myList}. */
    private DefaultListModel<String> listModel;
    /** Text field for specifying what to add to the game list. */
    private JTextField addField;
    /** Text field for specifying what to remove from the game list. */
    private JTextField removeField;

    /** Button that triggers adding a game (or range/all) to My List. */
    private JButton addBtn;
    /** Button that triggers removing a game (or range/all) from My List. */
    private JButton removeBtn;
    /** Button that clears all games from My List. */
    private JButton clearBtn;

    // -----------------------------------------------------------------------
    // Status bar
    // -----------------------------------------------------------------------

    /** Label at the bottom of the window that shows contextual status messages. */
    private JLabel statusLabel;

    // ---------------------------
    // Constructor
    // ---------------------------
    /**
     * Constructs and lays out the main application window.
     *
     * <p>The window is centred on screen and sized to 1000 × 700 px by
     * default. It does <em>not</em> become visible until
     * {@link #setVisible(boolean)} is called externally (normally after
     * {@link #setController(GUIController)} has been invoked).</p>
     */
    public GUIView() {
        super("BGArena Planner");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        buildUI();
    }

    // ---------------------------
    // Build UI
    // ---------------------------

    /**
     * Assembles the full window layout from its three sub-panels.
     */
    private void buildUI() {
        setLayout(new BorderLayout());

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }
    public String getFilterField() {
        return sortCombo.getSelectedItem().toString();
    }

    public String getOperator() {
        return operatorCombo.getSelectedItem().toString();
    }

    public String getFilterValue() {
        return filterField.getText().trim();
    }
    // ---------------------------
    // Top (Filter)
    // ---------------------------
    /**
     * Builds the top filter panel containing the column selector, operator
     * selector, value field, sort-direction toggles, and action buttons.
     *
     * @return the fully constructed top {@link JPanel}
     */
    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout());

        filterField = new JTextField(20);

        sortCombo = new JComboBox<>(new String[]{
                "Name", "Rating", "Difficulty", "Rank",
                "Min Players", "Max Players",
                "Min Time", "Max Time", "Year"
        });
        operatorCombo = new JComboBox<>(new String[]{
                ">", "<", ">=", "<=", "==", "!=", "~="
        });

        ascBtn = new JToggleButton("Asc", true);
        descBtn = new JToggleButton("Desc");

        ButtonGroup group = new ButtonGroup();
        group.add(ascBtn);
        group.add(descBtn);

        applyBtn = new JButton("Apply");
        resetBtn = new JButton("Reset");

        panel.add(new JLabel("Filter:"));
        panel.add(sortCombo);
        panel.add(operatorCombo);
        panel.add(filterField);
        panel.add(ascBtn);
        panel.add(descBtn);
        panel.add(applyBtn);
        panel.add(resetBtn);

        return panel;
    }

    // ---------------------------
    // Center (Table + My List)
    // ---------------------------
    /**
     * Builds the centre panel containing the results table on the left and
     * the My List panel on the right, arranged in a 50/50 split.
     *
     * @return the fully constructed centre {@link JPanel}
     */
    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2));

        // Table
        String[] cols = {"#", "Name", "Rating", "Difficulty", "Rank",
                "MinP", "MaxP", "MinT", "MaxT", "Year"};

        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);

        JScrollPane tableScroll = new JScrollPane(table);

        // My List
        listModel = new DefaultListModel<>();
        myList = new JList<>(listModel);

        JScrollPane listScroll = new JScrollPane(myList);

        panel.add(tableScroll);
        panel.add(listScroll);

        return panel;
    }

    // ---------------------------
    // Bottom (Controls + Status)
    // ---------------------------
    /**
     * Builds the bottom panel containing the Add / Remove / Clear controls
     * and the status label.
     *
     * @return the fully constructed bottom {@link JPanel}
     */
    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel controls = new JPanel(new FlowLayout());

        addField = new JTextField(10);
        removeField = new JTextField(10);

        addBtn = new JButton("Add");
        removeBtn = new JButton("Remove");
        clearBtn = new JButton("Clear");

        controls.add(new JLabel("Add:"));
        controls.add(addField);
        controls.add(addBtn);

        controls.add(new JLabel("Remove:"));
        controls.add(removeField);
        controls.add(removeBtn);

        controls.add(clearBtn);

        statusLabel = new JLabel("Ready");

        panel.add(controls, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    // ---------------------------
    // Controller hookup
    // ---------------------------
    /**
     * Registers the controller and wires all widget event listeners to the
     * corresponding handler methods on the controller.
     *
     * <p>This method must be called <em>before</em> the window is made
     * visible so that all interactions are properly dispatched.</p>
     *
     * @param c the controller to register (non-null)
     */
    public void setController(GUIController c) {
        this.controller = c;
        wireEvents();
    }
    /**
     * Attaches {@link ActionListener} and {@link MouseListener} instances to
     * all interactive widgets, delegating each event to the appropriate
     * controller handler.
     */
    private void wireEvents() {
        applyBtn.addActionListener(e -> controller.handleApplyFilter());
        resetBtn.addActionListener(e -> controller.handleReset());

        filterField.addActionListener(e -> controller.handleApplyFilter());

        addBtn.addActionListener(e -> controller.handleAddToList());
        removeBtn.addActionListener(e -> controller.handleRemoveFromList());
        clearBtn.addActionListener(e -> controller.handleClearList());

        table.addMouseListener(new MouseAdapter() {
            /**
             * Handles double-click on a results-table row by forwarding the
             * event to {@link GUIController#handleDoubleClickAdd()}.
             *
             * @param e the mouse event
             */
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    controller.handleDoubleClickAdd();
                }
            }
        });
    }

    // ---------------------------
    // Methods used by controller
    // ---------------------------
    /**
     * Returns the label of the currently selected column in the sort/filter
     * combo box (e.g. {@code "Name"}, {@code "Rating"}).
     *
     * @return the selected column label as a {@link String}
     */
    public String getFilterText() {
        return filterField.getText().trim();
    }

    public GameData getSelectedSortColumn() {
        GameData[] mapping = {
                GameData.NAME, GameData.RATING, GameData.DIFFICULTY, GameData.RANK,
                GameData.MIN_PLAYERS, GameData.MAX_PLAYERS,
                GameData.MIN_TIME, GameData.MAX_TIME, GameData.YEAR
        };
        return mapping[sortCombo.getSelectedIndex()];
    }
    /**
     * Returns whether ascending sort order is currently selected.
     *
     * @return {@code true} if ascending is selected; {@code false} if
     *         descending is selected
     */
    public boolean isAscending() {
        return ascBtn.isSelected();
    }

    /**
     * Returns the trimmed, lower-cased text from the Add field.
     *
     * @return the add-field value, never {@code null}
     */

    public String getAddFieldText() {
        return addField.getText().trim().toLowerCase();
    }


    /**
     * Returns the trimmed, lower-cased text from the Remove field.
     *
     * @return the remove-field value, never {@code null}
     */
    public String getRemoveFieldText() {
        return removeField.getText().trim().toLowerCase();
    }


    /**
     * Returns the row indices of all currently selected rows in the results
     * table (0-based).
     *
     * @return an {@code int[]} of selected row indices; empty if none selected
     */
    public int[] getSelectedTableRows() {
        return table.getSelectedRows();
    }

    /**
     * Clears the text in the Add field after a successful add operation.
     */
    public void clearAddField() {
        addField.setText("");
    }
    /**
     * Clears the text in the Remove field after a successful remove operation.
     */
    public void clearRemoveField() {
        removeField.setText("");
    }
    /**
     * Replaces the contents of the results table with the supplied list of
     * board games.
     *
     * <p>Each row contains: row number, name, rating, difficulty, rank,
     * min/max players, min/max play time, and year published. The
     * {@code sortCol} parameter is accepted for future use (e.g. highlighting
     * the active sort column) but is not currently applied.</p>
     *
     * @param games   the ordered list of games to display (non-null)
     * @param sortCol the column currently used for sorting (informational)
     */
    public void updateResultsTable(List<BoardGame> games, GameData sortCol) {
        tableModel.setRowCount(0);
        int i = 1;
        for (BoardGame g : games) {
            tableModel.addRow(new Object[]{
                    i++,
                    g.getName(),
                    g.getRating(),
                    g.getDifficulty(),
                    g.getRank(),
                    g.getMinPlayers(),
                    g.getMaxPlayers(),
                    g.getMinPlayTime(),
                    g.getMaxPlayTime(),
                    g.getYearPublished()
            });
        }
    }
    /**
     * Replaces the contents of the My List panel with the supplied list of
     * game names, displayed in the order provided.
     *
     * @param names the game names to display (non-null)
     */
    public void updateMyList(List<String> names) {
        listModel.clear();
        for (String n : names) listModel.addElement(n);
    }
    /**
     * Updates the status label text at the bottom of the window.
     *
     * @param msg the status message to display (non-null)
     */
    public void setStatus(String msg) {
        statusLabel.setText(msg);
    }
    /**
     * Displays a modal error dialog with the given message.
     *
     * @param msg the error message to show (non-null)
     */
    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

}