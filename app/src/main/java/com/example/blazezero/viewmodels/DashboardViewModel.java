package com.example.blazezero.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.blazezero.models.DeviceData;
import com.example.blazezero.models.FireAlert;
import com.example.blazezero.repositories.DashboardRepository;

public class DashboardViewModel extends ViewModel {
    private final DashboardRepository repository;

    public DashboardViewModel() {
        this.repository = DashboardRepository.getInstance();
    }

    public LiveData<DeviceData> getDeviceData() {
        return repository.getDeviceData();
    }

    public LiveData<FireAlert> getFireAlert() {
        return repository.getFireAlert();
    }
}
