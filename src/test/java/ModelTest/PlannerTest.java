package student;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GUIController}.
 *
 * <p>Uses hand-rolled stub/spy objects for {@link GUIView}, {@link IPlanner},
 * and {@link IGameList} so that no Swing display code runs during tests.
 * Each stub records the calls made to it and provides configurable return
 * values so that every controller code path can be exercised.</p>
 *
 * <p>Test categories:
 * <ul>
 *   <li>Constructor validation and initial-load behaviour</li>
 *   <li>{@code handleApplyFilter()} — success and error paths</li>
 *   <li>{@code handleReset()}</li>
 *   <li>{@code handleAddToList()} — success, empty input, error</li>
 *   <li>{@code handleRemoveFromList()} — success, empty input, error</li>
 *   <li>{@code handleClearList()}</li>
 *   <li>{@code handleDoubleClickAdd()} — success, no selection, duplicate</li>
 *   <li>{@code handleAddSelected()} — single, multiple, none selected</li>
 * </ul>
 * </p>
 */
public class GUIControllerTest {

    // -----------------------------------------------------------------------
    // Stub / spy implementations
    // -----------------------------------------------------------------------

    /**
     * Minimal stub for {@link GUIView} that records every call made to it
     * and returns configurable values from the "read" accessors.
     */
    static class StubView extends GUIView {

        // --- configurable inputs (what the controller reads) ---
        String  filterField     = "Name";
        String  operator        = "~=";
        String  filterValue     = "";
        boolean ascending       = true;
        GameData sortColumn     = GameData.NAME;
        String  addFieldText    = "";
        String  removeFieldText = "";
        int[]   selectedRows    = new int[0];

        // --- recorded outputs (what the controller writes) ---
        List<List<BoardGame>> tableUpdates  = new ArrayList<>();
        List<List<String>>    listUpdates   = new ArrayList<>();
        List<String>          statusMessages = new ArrayList<>();
        List<String>          errorMessages  = new ArrayList<>();
        int                   addFieldClears   = 0;
        int                   removeFieldClears = 0;
        GUIController         registeredController;

        StubView() {
            // Do NOT call super() with display; override everything we need.
        }

        @Override public void setController(GUIController c) { registeredController = c; }
        @Override public String  getFilterField()            { return filterField; }
        @Override public String  getOperator()               { return operator; }
        @Override public String  getFilterValue()            { return filterValue; }
        @Override public GameData getSelectedSortColumn()    { return sortColumn; }
        @Override public boolean isAscending()               { return ascending; }
        @Override public String  getAddFieldText()           { return addFieldText; }
        @Override public String  getRemoveFieldText()        { return removeFieldText; }
        @Override public int[]   getSelectedTableRows()      { return selectedRows; }

        @Override
        public void updateResultsTable(List<BoardGame> games, GameData sortCol) {
            tableUpdates.add(new ArrayList<>(games));
        }

        @Override
        public void updateMyList(List<String> names) {
            listUpdates.add(new ArrayList<>(names));
        }

        @Override public void setStatus(String msg) { statusMessages.add(msg); }
        @Override public void showError(String msg) { errorMessages.add(msg); }
        @Override public void clearAddField()       { addFieldClears++; }
        @Override public void clearRemoveField()    { removeFieldClears++; }

        /** Returns the last status message, or null if none recorded. */
        String lastStatus() {
            return statusMessages.isEmpty() ? null
                    : statusMessages.get(statusMessages.size() - 1);
        }

        /** Returns the last error message, or null if none recorded. */
        String lastError() {
            return errorMessages.isEmpty() ? null
                    : errorMessages.get(errorMessages.size() - 1);
        }
    }

    /**
     * Stub {@link IPlanner} that counts calls and returns a configurable
     * fixed list of games (or throws on demand).
     */
    static class StubPlanner implements IPlanner {
        List<BoardGame> gamesForFilter = new ArrayList<>();
        boolean throwOnFilter = false;
        int     resetCallCount = 0;
        String  lastFilter;
        GameData lastSortOn;
        boolean  lastAscending;

        @Override
        public Stream<BoardGame> filter(String filter) {
            return filter(filter, GameData.NAME, true);
        }

        @Override
        public Stream<BoardGame> filter(String filter, GameData sortOn) {
            return filter(filter, sortOn, true);
        }

        @Override
        public Stream<BoardGame> filter(String filter, GameData sortOn, boolean ascending) {
            lastFilter    = filter;
            lastSortOn    = sortOn;
            lastAscending = ascending;
            if (throwOnFilter) {
                throw new IllegalArgumentException("bad filter");
            }
            return gamesForFilter.stream();
        }

        @Override
        public void reset() {
            resetCallCount++;
        }
    }

    /**
     * Stub {@link IGameList} that delegates to a real {@link GameList} and
     * additionally records calls for assertion purposes.
     */
    static class StubGameList implements IGameList {
        private final GameList delegate = new GameList();
        boolean throwOnAdd    = false;
        boolean throwOnRemove = false;
        int     addCallCount    = 0;
        int     removeCallCount = 0;
        int     clearCallCount  = 0;
        String  lastAddStr;
        String  lastRemoveStr;

        @Override
        public List<String> getGameNames() { return delegate.getGameNames(); }

        @Override
        public void clear() {
            clearCallCount++;
            delegate.clear();
        }

        @Override
        public int count() { return delegate.count(); }

        @Override
        public void saveGame(String filename) { delegate.saveGame(filename); }

        @Override
        public void addToList(String str, Stream<BoardGame> filtered) {
            addCallCount++;
            lastAddStr = str;
            if (throwOnAdd) throw new IllegalArgumentException("add error");
            delegate.addToList(str, filtered);
        }

        @Override
        public void removeFromList(String str) {
            removeCallCount++;
            lastRemoveStr = str;
            if (throwOnRemove) throw new IllegalArgumentException("remove error");
            delegate.removeFromList(str);
        }
    }

    // -----------------------------------------------------------------------
    // Fixtures
    // -----------------------------------------------------------------------

    private BoardGame catan;
    private BoardGame pandemic;
    private BoardGame gloomhaven;

    private StubView     view;
    private StubPlanner  planner;
    private StubGameList gameList;
    private GUIController controller;

    @BeforeEach
    void setUp() {
        catan      = new BoardGame("Catan",      1, 3, 4,  60, 120, 2.31, 132, 7.15, 1995);
        pandemic   = new BoardGame("Pandemic",   2, 2, 4,  45,  60, 2.41,  75, 7.63, 2008);
        gloomhaven = new BoardGame("Gloomhaven", 3, 1, 4, 120, 180, 3.86,   1, 8.79, 2017);

        view     = new StubView();
        planner  = new StubPlanner();
        gameList = new StubGameList();

        planner.gamesForFilter = List.of(catan, pandemic, gloomhaven);

        controller = new GUIController(planner, gameList, view);
        // reset counters after construction so tests start clean
        view.tableUpdates.clear();
        view.listUpdates.clear();
        view.statusMessages.clear();
        view.errorMessages.clear();
    }

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    @Test
    void constructor_nullPlanner_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new GUIController(null, gameList, view));
    }

    @Test
    void constructor_nullGameList_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new GUIController(planner, null, view));
    }

    @Test
    void constructor_nullView_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new GUIController(planner, gameList, null));
    }

    @Test
    void constructor_registersItselfWithView() {
        assertEquals(controller, view.registeredController);
    }

    @Test
    void constructor_populatesTableWithAllGames() {
        // Initial load happens in constructor; we cleared counters after, but
        // re-create to observe the table update during construction.
        StubView   v2 = new StubView();
        StubPlanner p2 = new StubPlanner();
        p2.gamesForFilter = List.of(catan, pandemic);
        new GUIController(p2, new StubGameList(), v2);

        assertFalse(v2.tableUpdates.isEmpty());
        assertEquals(2, v2.tableUpdates.get(0).size());
    }

    @Test
    void constructor_setsStatusWithGameCount() {
        StubView  v2 = new StubView();
        StubPlanner p2 = new StubPlanner();
        p2.gamesForFilter = List.of(catan);
        new GUIController(p2, new StubGameList(), v2);

        assertTrue(v2.lastStatus().contains("1"));
    }

    // -----------------------------------------------------------------------
    // handleApplyFilter
    // -----------------------------------------------------------------------

    @Test
    void handleApplyFilter_callsPlannerWithComposedFilter() {
        view.filterField = "Name";
        view.operator    = "~=";
        view.filterValue = "catan";
        view.sortColumn  = GameData.NAME;
        view.ascending   = true;

        controller.handleApplyFilter();

        // The controller lower-cases and strips spaces:
        assertTrue(planner.lastFilter.contains("~="));
        assertTrue(planner.lastFilter.contains("catan"));
    }

    @Test
    void handleApplyFilter_updatesTableWithFilteredGames() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();

        assertFalse(view.tableUpdates.isEmpty());
        assertEquals(1, view.tableUpdates.get(view.tableUpdates.size() - 1).size());
    }

    @Test
    void handleApplyFilter_setsStatusWithCount() {
        planner.gamesForFilter = List.of(catan, pandemic);
        controller.handleApplyFilter();
        assertTrue(view.lastStatus().contains("2"));
    }

    @Test
    void handleApplyFilter_plannerThrows_showsError() {
        planner.throwOnFilter = true;
        controller.handleApplyFilter();

        assertNotNull(view.lastError());
        assertTrue(view.lastError().contains("bad filter"));
    }

    @Test
    void handleApplyFilter_plannerThrows_setsErrorStatus() {
        planner.throwOnFilter = true;
        controller.handleApplyFilter();
        assertTrue(view.lastStatus().toLowerCase().contains("error"));
    }

    @Test
    void handleApplyFilter_usesViewSortColumn() {
        view.sortColumn  = GameData.RATING;
        view.ascending   = false;
        controller.handleApplyFilter();

        assertEquals(GameData.RATING, planner.lastSortOn);
        assertFalse(planner.lastAscending);
    }

    // -----------------------------------------------------------------------
    // handleReset
    // -----------------------------------------------------------------------

    @Test
    void handleReset_callsPlannerReset() {
        controller.handleReset();
        assertEquals(1, planner.resetCallCount);
    }

    @Test
    void handleReset_thenFilterIsEmpty() {
        controller.handleReset();
        // After reset, controller calls filter("") to repopulate table
        assertEquals("", planner.lastFilter);
    }

    @Test
    void handleReset_updatesTable() {
        planner.gamesForFilter = List.of(catan, pandemic, gloomhaven);
        controller.handleReset();
        assertFalse(view.tableUpdates.isEmpty());
    }

    @Test
    void handleReset_setsStatusWithCount() {
        planner.gamesForFilter = List.of(catan, pandemic, gloomhaven);
        controller.handleReset();
        assertTrue(view.lastStatus().contains("3"));
    }

    // -----------------------------------------------------------------------
    // handleAddToList
    // -----------------------------------------------------------------------

    @Test
    void handleAddToList_emptyInput_setsStatusOnly() {
        view.addFieldText = "";
        controller.handleAddToList();
        assertEquals(0, gameList.addCallCount);
        assertNotNull(view.lastStatus());
    }

    @Test
    void handleAddToList_placeholderText_setsStatusOnly() {
        view.addFieldText = "e.g. 1-3";
        controller.handleAddToList();
        assertEquals(0, gameList.addCallCount);
    }

    @Test
    void handleAddToList_validIndex_callsGameListAdd() {
        // pre-load the planner's "last filtered" list via an initial filter call
        planner.gamesForFilter = List.of(catan, pandemic, gloomhaven);
        controller.handleApplyFilter();

        view.addFieldText = "1";
        controller.handleAddToList();

        assertEquals(1, gameList.addCallCount);
        assertEquals("1", gameList.lastAddStr);
    }

    @Test
    void handleAddToList_success_clearsAddField() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.addFieldText = "1";
        controller.handleAddToList();

        assertEquals(1, view.addFieldClears);
    }

    @Test
    void handleAddToList_success_refreshesMyList() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.addFieldText = "1";
        controller.handleAddToList();

        assertFalse(view.listUpdates.isEmpty());
    }

    @Test
    void handleAddToList_gameListThrows_showsError() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.addFieldText   = "1";
        gameList.throwOnAdd = true;
        controller.handleAddToList();

        assertNotNull(view.lastError());
        assertTrue(view.lastError().contains("add error"));
    }

    @Test
    void handleAddToList_gameListThrows_doesNotClearField() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.addFieldText   = "1";
        gameList.throwOnAdd = true;
        controller.handleAddToList();

        assertEquals(0, view.addFieldClears);
    }

    // -----------------------------------------------------------------------
    // handleRemoveFromList
    // -----------------------------------------------------------------------

    @Test
    void handleRemoveFromList_emptyInput_setsStatusOnly() {
        view.removeFieldText = "";
        controller.handleRemoveFromList();
        assertEquals(0, gameList.removeCallCount);
        assertNotNull(view.lastStatus());
    }

    @Test
    void handleRemoveFromList_placeholderText_setsStatusOnly() {
        view.removeFieldText = "e.g. 1";
        controller.handleRemoveFromList();
        assertEquals(0, gameList.removeCallCount);
    }

    @Test
    void handleRemoveFromList_validName_callsGameListRemove() {
        // add catan first so removal succeeds
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.addFieldText = "1";
        controller.handleAddToList();

        view.removeFieldText = "catan";
        controller.handleRemoveFromList();

        assertEquals(1, gameList.removeCallCount);
        assertEquals("catan", gameList.lastRemoveStr);
    }

    @Test
    void handleRemoveFromList_success_clearsRemoveField() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.addFieldText = "1";
        controller.handleAddToList();

        view.removeFieldText = "catan";
        controller.handleRemoveFromList();

        assertEquals(1, view.removeFieldClears);
    }

    @Test
    void handleRemoveFromList_success_refreshesMyList() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.addFieldText = "1";
        controller.handleAddToList();
        int listUpdatesBeforeRemove = view.listUpdates.size();

        view.removeFieldText = "catan";
        controller.handleRemoveFromList();

        assertTrue(view.listUpdates.size() > listUpdatesBeforeRemove);
    }

    @Test
    void handleRemoveFromList_gameListThrows_showsError() {
        view.removeFieldText      = "someGame";
        gameList.throwOnRemove    = true;
        controller.handleRemoveFromList();

        assertNotNull(view.lastError());
    }

    // -----------------------------------------------------------------------
    // handleClearList
    // -----------------------------------------------------------------------

    @Test
    void handleClearList_callsGameListClear() {
        controller.handleClearList();
        assertEquals(1, gameList.clearCallCount);
    }

    @Test
    void handleClearList_refreshesMyList() {
        int before = view.listUpdates.size();
        controller.handleClearList();
        assertTrue(view.listUpdates.size() > before);
    }

    @Test
    void handleClearList_setsStatus() {
        controller.handleClearList();
        assertNotNull(view.lastStatus());
        assertTrue(view.lastStatus().toLowerCase().contains("clear"));
    }

    // -----------------------------------------------------------------------
    // handleDoubleClickAdd
    // -----------------------------------------------------------------------

    @Test
    void handleDoubleClickAdd_noRowSelected_doesNothing() {
        view.selectedRows = new int[0];
        controller.handleDoubleClickAdd();
        assertEquals(0, gameList.addCallCount);
    }

    @Test
    void handleDoubleClickAdd_rowSelected_addsGame() {
        planner.gamesForFilter = List.of(catan, pandemic);
        controller.handleApplyFilter();
        view.selectedRows = new int[]{0}; // row 0 → index 1
        controller.handleDoubleClickAdd();

        assertEquals(1, gameList.count());
    }

    @Test
    void handleDoubleClickAdd_success_refreshesMyList() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.selectedRows = new int[]{0};
        int before = view.listUpdates.size();
        controller.handleDoubleClickAdd();
        assertTrue(view.listUpdates.size() > before);
    }

    @Test
    void handleDoubleClickAdd_success_setsStatusWithGameName() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.selectedRows = new int[]{0};
        controller.handleDoubleClickAdd();
        assertTrue(view.lastStatus().contains("Catan"));
    }

    @Test
    void handleDoubleClickAdd_duplicate_setsStatusMessage() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.selectedRows = new int[]{0};
        controller.handleDoubleClickAdd(); // first add succeeds
        controller.handleDoubleClickAdd(); // second is duplicate
        // status should mention "already" or similar — just verify it is set
        assertNotNull(view.lastStatus());
    }

    // -----------------------------------------------------------------------
    // handleAddSelected
    // -----------------------------------------------------------------------

    @Test
    void handleAddSelected_noRowsSelected_setsStatus() {
        view.selectedRows = new int[0];
        controller.handleAddSelected();
        assertNotNull(view.lastStatus());
        assertEquals(0, gameList.count());
    }

    @Test
    void handleAddSelected_singleRow_addsOneGame() {
        planner.gamesForFilter = List.of(catan, pandemic, gloomhaven);
        controller.handleApplyFilter();
        view.selectedRows = new int[]{1}; // row 1 → pandemic
        controller.handleAddSelected();
        assertEquals(1, gameList.count());
    }

    @Test
    void handleAddSelected_multipleRows_addsEach() {
        planner.gamesForFilter = List.of(catan, pandemic, gloomhaven);
        controller.handleApplyFilter();
        view.selectedRows = new int[]{0, 1, 2}; // all three
        controller.handleAddSelected();
        assertEquals(3, gameList.count());
    }

    @Test
    void handleAddSelected_duplicateRowsSilentlySkipped() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.selectedRows = new int[]{0};
        controller.handleAddSelected(); // adds catan
        controller.handleAddSelected(); // duplicate — skipped silently
        assertEquals(1, gameList.count());
    }

    @Test
    void handleAddSelected_refreshesMyList() {
        planner.gamesForFilter = List.of(catan);
        controller.handleApplyFilter();
        view.selectedRows = new int[]{0};
        int before = view.listUpdates.size();
        controller.handleAddSelected();
        assertTrue(view.listUpdates.size() > before);
    }
}