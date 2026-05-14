package com.organdonor.presentation.viewmodel;

import com.organdonor.business.service.OrganService;
import com.organdonor.config.ServiceLocator;
import com.organdonor.data.entity.DonorOrgan;
import com.organdonor.data.entity.DonorOrgan.Status;
import com.organdonor.data.entity.OrganType;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class OrganViewModel {

    private static final Logger log = LoggerFactory.getLogger(OrganViewModel.class);

    private final OrganService organService;

    private final ObservableList<DonorOrgan> organs      = FXCollections.observableArrayList();
    private final ObservableList<OrganType>  organTypes  = FXCollections.observableArrayList();
    private final ObjectProperty<DonorOrgan> selected    = new SimpleObjectProperty<>();
    private final StringProperty             filterStatus = new SimpleStringProperty("Усі");
    private final StringProperty             errorMessage = new SimpleStringProperty("");
    private final StringProperty             successMessage = new SimpleStringProperty("");
    private final BooleanProperty            loading     = new SimpleBooleanProperty(false);

    
    private final ObservableList<String[]> organStats   = FXCollections.observableArrayList();
    private final ObservableList<String[]> bloodTypeStats = FXCollections.observableArrayList();

    public OrganViewModel() {
        this.organService = ServiceLocator.getInstance().getOrganService();
        loadOrganTypes();
        loadOrgans();
        loadStatistics();
    }

    
    public void loadOrgans() {
        loading.set(true);
        errorMessage.set("");
        try {
            String st = filterStatus.get();
            List<DonorOrgan> list;
            if ("Усі".equals(st) || st == null || st.isBlank()) {
                list = organService.findAll();
            } else {
                list = organService.findByStatus(Status.valueOf(st));
            }
            organs.setAll(list);
        } catch (Exception e) {
            log.error("Error loading organs", e);
            errorMessage.set("Помилка завантаження: " + e.getMessage());
        } finally {
            loading.set(false);
        }
    }

    
    public void loadByDonorId(Integer donorId) {
        loading.set(true);
        try {
            organs.setAll(organService.findByDonorId(donorId));
        } catch (Exception e) {
            errorMessage.set("Помилка: " + e.getMessage());
        } finally {
            loading.set(false);
        }
    }

    
    public boolean save(DonorOrgan organ) {
        errorMessage.set("");
        successMessage.set("");
        try {
            organService.save(organ);
            loadOrgans();
            loadStatistics();
            successMessage.set("Запис збережено");
            return true;
        } catch (Exception e) {
            errorMessage.set("Помилка збереження: " + e.getMessage());
            return false;
        }
    }

    
    public boolean changeStatus(Status newStatus) {
        DonorOrgan sel = selected.get();
        if (sel == null) {
            errorMessage.set("Виберіть запис");
            return false;
        }
        try {
            organService.updateStatus(sel.getId(), newStatus);
            loadOrgans();
            loadStatistics();
            successMessage.set("Статус змінено на " + newStatus);
            return true;
        } catch (Exception e) {
            errorMessage.set("Помилка: " + e.getMessage());
            return false;
        }
    }

    
    public boolean deleteSelected() {
        DonorOrgan sel = selected.get();
        if (sel == null) {
            errorMessage.set("Виберіть запис для видалення");
            return false;
        }
        try {
            organService.delete(sel.getId());
            organs.remove(sel);
            selected.set(null);
            loadStatistics();
            successMessage.set("Запис видалено");
            return true;
        } catch (Exception e) {
            errorMessage.set("Помилка видалення: " + e.getMessage());
            return false;
        }
    }

    private void loadOrganTypes() {
        try {
            organTypes.setAll(organService.findAllOrganTypes());
        } catch (Exception e) {
            log.warn("Error loading organ types", e);
        }
    }

    
    public void loadStatistics() {
        try {
            organStats.setAll(organService.getOrganStatistics());
            bloodTypeStats.setAll(organService.getDonorsByBloodTypeStats());
        } catch (Exception e) {
            log.warn("Error loading organ statistics", e);
        }
    }

    
    public ObservableList<DonorOrgan> getOrgans()          { return organs; }
    public ObservableList<OrganType>  getOrganTypes()       { return organTypes; }
    public ObjectProperty<DonorOrgan> selectedProperty()   { return selected; }
    public StringProperty filterStatusProperty()            { return filterStatus; }
    public StringProperty errorMessageProperty()            { return errorMessage; }
    public StringProperty successMessageProperty()          { return successMessage; }
    public BooleanProperty loadingProperty()                { return loading; }
    public ObservableList<String[]> getOrganStats()         { return organStats; }
    public ObservableList<String[]> getBloodTypeStats()     { return bloodTypeStats; }
}
