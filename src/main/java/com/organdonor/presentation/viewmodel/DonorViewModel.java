package com.organdonor.presentation.viewmodel;

import com.organdonor.business.dto.DonorDto;
import com.organdonor.business.service.DonorService;
import com.organdonor.business.validation.ValidationException;
import com.organdonor.config.ServiceLocator;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class DonorViewModel {

    private static final Logger log = LoggerFactory.getLogger(DonorViewModel.class);

    private final DonorService donorService;

    
    private final ObservableList<DonorDto> donors          = FXCollections.observableArrayList();
    private final ObjectProperty<DonorDto> selectedDonor   = new SimpleObjectProperty<>();
    private final StringProperty           searchQuery      = new SimpleStringProperty("");
    private final StringProperty           filterBloodType  = new SimpleStringProperty("Усі");
    private final StringProperty           filterStatus     = new SimpleStringProperty("Усі");
    private final StringProperty           errorMessage     = new SimpleStringProperty("");
    private final StringProperty           successMessage   = new SimpleStringProperty("");
    private final BooleanProperty          loading          = new SimpleBooleanProperty(false);

    
    private final IntegerProperty statActive   = new SimpleIntegerProperty(0);
    private final IntegerProperty statDeceased = new SimpleIntegerProperty(0);
    private final IntegerProperty statInactive = new SimpleIntegerProperty(0);
    private final IntegerProperty statTotal    = new SimpleIntegerProperty(0);

    public DonorViewModel() {
        this.donorService = ServiceLocator.getInstance().getDonorService();
        loadDonors();
    }

    
    public void loadDonors() {
        loading.set(true);
        errorMessage.set("");
        try {
            List<DonorDto> list = applyFilters();
            donors.setAll(list);
            updateStatistics();
        } catch (Exception e) {
            log.error("Error loading donors", e);
            errorMessage.set("Помилка завантаження даних: " + e.getMessage());
        } finally {
            loading.set(false);
        }
    }

    
    public void search() {
        loading.set(true);
        errorMessage.set("");
        try {
            String query = searchQuery.get();
            List<DonorDto> result = (query == null || query.isBlank())
                    ? donorService.findAll()
                    : donorService.search(query.trim());
            donors.setAll(result);
        } catch (Exception e) {
            errorMessage.set("Помилка пошуку: " + e.getMessage());
        } finally {
            loading.set(false);
        }
    }

    
    public boolean saveDonor(DonorDto dto) {
        errorMessage.set("");
        successMessage.set("");
        try {
            DonorDto saved = donorService.save(dto);
            loadDonors();
            successMessage.set("Донор " + saved.getFullName() + " успішно збережений");
            return true;
        } catch (ValidationException e) {
            errorMessage.set(String.join("\n", e.getErrors()));
            return false;
        } catch (Exception e) {
            log.error("Error saving donor", e);
            errorMessage.set("Помилка збереження: " + e.getMessage());
            return false;
        }
    }

    
    public boolean deleteSelected() {
        DonorDto selected = selectedDonor.get();
        if (selected == null) {
            errorMessage.set("Виберіть донора для видалення");
            return false;
        }
        try {
            donorService.delete(selected.getId());
            donors.remove(selected);
            selectedDonor.set(null);
            successMessage.set("Донора видалено");
            updateStatistics();
            return true;
        } catch (Exception e) {
            errorMessage.set("Помилка видалення: " + e.getMessage());
            return false;
        }
    }

    private List<DonorDto> applyFilters() {
        String bt = filterBloodType.get();
        String st = filterStatus.get();

        if (!"Усі".equals(bt) && bt != null && !bt.isBlank()) {
            return donorService.findByBloodType(bt);
        }
        if (!"Усі".equals(st) && st != null && !st.isBlank()) {
            return donorService.findByStatus(st);
        }
        return donorService.findAll();
    }

    private void updateStatistics() {
        try {
            DonorService.DonorStatistics stats = donorService.getStatistics();
            statActive.set(stats.totalActive());
            statDeceased.set(stats.totalDeceased());
            statInactive.set(stats.totalInactive());
            statTotal.set(stats.totalOrgans());
        } catch (Exception e) {
            log.warn("Error updating statistics", e);
        }
    }

    

    public ObservableList<DonorDto>  getDonors()          { return donors; }
    public ObjectProperty<DonorDto>  selectedDonorProperty() { return selectedDonor; }
    public StringProperty            searchQueryProperty()   { return searchQuery; }
    public StringProperty            filterBloodTypeProperty() { return filterBloodType; }
    public StringProperty            filterStatusProperty()  { return filterStatus; }
    public StringProperty            errorMessageProperty()  { return errorMessage; }
    public StringProperty            successMessageProperty(){ return successMessage; }
    public BooleanProperty           loadingProperty()       { return loading; }
    public IntegerProperty           statActiveProperty()    { return statActive; }
    public IntegerProperty           statDeceasedProperty()  { return statDeceased; }
    public IntegerProperty           statInactiveProperty()  { return statInactive; }
    public IntegerProperty           statTotalProperty()     { return statTotal; }
}
