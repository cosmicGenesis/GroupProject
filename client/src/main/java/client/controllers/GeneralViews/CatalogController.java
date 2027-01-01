package client.controllers.GeneralViews;

import client.events.SuppliersLoadedEvent;
import client.events.WarningEvent;
import client.main.SimpleClient;
import client.utils.ScreenManager;
import entities.data.supplier.services.ServiceType;
import entities.data.users.Supplier;
import entities.utils.communication.Request;
import entities.utils.communication.SqlFilter;
import entities.utils.communication.payloads.requests.DataRequest;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CatalogController {

    @FXML
    private Pagination pagination;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<ServiceType.ServiceCategory> serviceFilter;

    @FXML
    private TextField cityFilter;

    @FXML
    private ComboBox<Integer> ratingFilter;

    @FXML
    private TableView<Supplier> supplierList;

    private static final int ROWS_PER_PAGE = 10;
    private final ObservableList<Supplier> data = FXCollections.observableArrayList();
    private final ObservableList<Supplier> displayData = FXCollections.observableArrayList();
    private final SortedList<Supplier> sortedData = new SortedList<>(displayData);
    private final ObservableList<Supplier> pageData = FXCollections.observableArrayList();

    private boolean loading = false;

    @FXML
    void displaySupplier(ActionEvent event) {
        //future go-to goes here
    }

    @FXML
    void goBack(ActionEvent event) throws IOException {
        ScreenManager.goBack();
    }

    @FXML
    void executeFilters(ActionEvent event) {
        updateFilteredData();
    }

    @FXML
    void clearFilters(ActionEvent event) {
        //clear fields
        searchField.setText("");
        cityFilter.setText("");
        ratingFilter.setValue(null);
        serviceFilter.setValue(null);
        //reset data
        updateFilteredData();
    }

    // ============== loading funcs ==============

    private Node buildLoadingPlaceholder() {
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(42, 42);

        Label label = new Label("Loading suppliers...");
        VBox box = new VBox(10, spinner, label);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private void setLoading(boolean loading) {
        this.loading = loading;

        searchField.setDisable(loading);
        cityFilter.setDisable(loading);
        serviceFilter.setDisable(loading);
        ratingFilter.setDisable(loading);
        pagination.setDisable(loading);

        if (loading) {
            supplierList.setPlaceholder(buildLoadingPlaceholder());
        }
    }

    // ============== setup and filters ==============
    private void updateFilteredData() {
        if (loading) {
            return;
        }

        //calc filters
        String rawNameQuery = searchField.getText();
        String nameQuery = (rawNameQuery == null) ? "" : rawNameQuery.trim().toLowerCase(Locale.ROOT);
        String rawCityQuery = cityFilter.getText();
        String cityQuery = (rawCityQuery == null) ? "" : rawCityQuery.trim().toLowerCase(Locale.ROOT);

        ServiceType.ServiceCategory cat = serviceFilter.getValue();
        Integer minRating = ratingFilter.getValue();

        // preform filters
        List<Supplier> filtered = new ArrayList<>();
        for( Supplier s: data) {
            if (s == null) {
                continue;
            }

            // check search fields
            if (!nameQuery.isEmpty() && !matchesSearch(s.getFullName(), nameQuery)) {
                continue;
            }
            if (!cityQuery.isEmpty() && !matchesSearch(s.getCity(), cityQuery)) {
                continue;
            }

            //rating
            if (minRating != null &&
                    (s.getRating() == null || s.getReviewCount() <= 0 || s.getRating() < minRating)) {
                continue;
            }

            //check service types
            if(cat != null && !hasServiceCat(s,cat)) {
                continue;
            }

            filtered.add(s);
        }

        //fill placeholders
        displayData.setAll(filtered);
        if (data.isEmpty()) {
            supplierList.setPlaceholder(new Label("No suppliers available."));
        } else if (filtered.isEmpty()) {
            supplierList.setPlaceholder(new Label("No suppliers match your filters."));
        }

        pagination.setCurrentPageIndex(0);
    }

    private boolean matchesSearch(String data, String query) {
        if (data != null && data.toLowerCase(Locale.ROOT).contains(query)) {
            return true;
        }
        return false;
    }

    private boolean hasServiceCat(Supplier s, ServiceType.ServiceCategory cat) {
        if(s==null || s.getServices() == null) {
            return false;
        } else {
            for (ServiceType service: s.getServices()) {
                if(service != null && service.getType() == cat) {
                    return true;
                }
            }
            return false;
        }
    }

    // ============== server events listeners ==============
    @Subscribe
    public void loadSuppliers(SuppliersLoadedEvent event) {
        //extract data from the event
        List<Supplier> loaded = (event.getSuppliers() == null)
            ? Collections.emptyList()
            : event.getSuppliers();
        Platform.runLater(()-> {
            setLoading(false);
            data.setAll(loaded);
            updateFilteredData();
        });
    }

    @Subscribe
    public void onWarningEvent(WarningEvent event) {
        Platform.runLater(()-> {
            if(loading){
                setLoading(false);
                supplierList.setPlaceholder(new Label("Failed to load suppliers."));
            }
        });
    }

    // ============== filter boxes funcs ==============

    // set up the closed-choice filters
    private void setupFilters(){
        serviceFilter.getItems().setAll(ServiceType.ServiceCategory.values());
        applyDisplayText(serviceFilter,this::formatServiceCategory);

        ratingFilter.getItems().setAll(Arrays.asList(1, 2, 3, 4, 5));
        applyDisplayText(ratingFilter, r -> (r == 5) ? "5 ★" : r + "+ ★");
    }

    // service type formatter
    private String formatServiceCategory(ServiceType.ServiceCategory category) {
        switch (category) {
            case DJ:       return "DJ & Music";
            case CATERING: return "Catering";
            case BAR:      return "Bar Services";
            case DECOR:    return "Decor & Styling";
            case VENUE:    return "Venue";
            case PHOTO:    return "Photography";
            case VIDEO:    return "Videography";
            default:       return category.name();
        }
    }

    //apply formatter to both boxes in dropdown and out of it
    private <T> void applyDisplayText(ComboBox<T> box, Function<T, String> formatter) {
        // Text for rows in the dropdown popup
        box.setCellFactory(listView -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : formatter.apply(item));
            }
        });

        // Text for the closed box (also restores promptText when cleared to null)
        box.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? box.getPromptText() : formatter.apply(item));
            }
        });
    }

    // ============== table setup ==============
    private void setupTable() {
        //Name
        TableColumn<Supplier,String> colName = new TableColumn<Supplier,String>("Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        //ServiceTypes
        TableColumn<Supplier,String> colService = new TableColumn<Supplier,String>("Service Type");
        colService.setCellValueFactory(cellData -> {
            Supplier s = cellData.getValue();
            Collection<ServiceType> services = (s == null) ? null : s.getServices();
            if (services == null || services.isEmpty()) {
                return new SimpleStringProperty("—");
            }

            String text = services.stream()
                    .filter(Objects::nonNull)
                    .map(ServiceType::getType)
                    .filter(Objects::nonNull)
                    .map(this::formatServiceCategory)
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(text.isEmpty() ? "—" : text);
        });

        //Area/location
        TableColumn<Supplier,String> colCity = new TableColumn<Supplier,String>("City");
        colCity.setCellValueFactory(new PropertyValueFactory<>("city"));

        //Email
        TableColumn<Supplier,String> colMail = new TableColumn<Supplier,String>("Email");
        colMail.setCellValueFactory(new PropertyValueFactory<>("email"));

        //Phone
        TableColumn<Supplier,String> colPhone = new TableColumn<Supplier,String>("Phone");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        //Rating + review count
        TableColumn<Supplier,String> colRating = new TableColumn<Supplier,String>("Rating");
        colRating.setCellValueFactory(cellData -> {
            Supplier s = cellData.getValue();

            if (s == null || s.getReviewCount() <= 0 || s.getRating() == null) {
                return new SimpleStringProperty("0.0/5 ★ (0)");
            } else {
                return new SimpleStringProperty(String.format(
                        Locale.ROOT,"%.1f/5 ★ (%d)",s.getRating(),s.getReviewCount())
                );
            }
        });

        supplierList.getColumns().addAll(colName,colService,colRating,colCity,colMail,colPhone);

        //setup sorted and pagination lists
        supplierList.setSortPolicy(table -> true);
        sortedData.comparatorProperty().bind(supplierList.comparatorProperty());
        supplierList.setItems(pageData);

        //reslice the page whenever filters update or a new sort
        sortedData.addListener((ListChangeListener<Supplier>) change ->
                syncPagination());

        pagination.setPageFactory(this::createPage);
        syncPagination();
    }

    // ============== pagination control ==============
    private void syncPagination() {
        //set page count
        int total = sortedData.size();
        int pageCount = Math.max(1, (total + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE);
        pagination.setPageCount(pageCount);

        // if new filter causes to shift out of page list
        int currentPage = pagination.getCurrentPageIndex();
        if (currentPage >= pageCount) {
            pagination.setCurrentPageIndex(pageCount - 1); // triggers createPage()
        } else {
            showPage(currentPage); // page index didn't change, so refresh the slice manually
        }
    }

    private Node createPage(int pageIndex) {
        showPage(pageIndex);
        // Return an empty placeholder node so Pagination doesn't duplicate the TableView
        return new VBox();
    }

    private void showPage(int pageIndex) {
        int total = sortedData.size();
        if (total == 0) {
            pageData.clear();
            return;
        }

        int fromIndex = Math.max(0, pageIndex) * ROWS_PER_PAGE;
        if (fromIndex >= total) {
            pageData.clear();
            return;
        }

        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, total);
        pageData.setAll(sortedData.subList(fromIndex, toIndex));
    }

    // =========== request shell and initialisation
    private void requestSuppliers() {
        setLoading(true);
        try {
            SimpleClient.getClient().sendRequest(new Request(
                    new DataRequest(
                            Supplier.class,
                            List.of(new SqlFilter(
                                    "supplierStatus",
                                    SqlFilter.Sign.NE,
                                    Supplier.SupplierStatus.BLOCKED
                            ),new SqlFilter(
                                    "supplierStatus",
                                    SqlFilter.Sign.NE,
                                    Supplier.SupplierStatus.PENDING
                            ),new SqlFilter(
                                    "supplierStatus",
                                    SqlFilter.Sign.NOT_NULL
                            ))
                    ),
                    Request.RequestType.REQUEST
            ));
        } catch (IOException e) {
            setLoading(false);
            supplierList.setPlaceholder(new Label("Failed to connect to server."));
            //TODO: change error display
        }
    }

    @FXML
    void initialize() {
        //register listening
        EventBus.getDefault().register(this);

        //prep columns and filters
        setupTable();
        setupFilters();

        //request data
        requestSuppliers();
    }
}
