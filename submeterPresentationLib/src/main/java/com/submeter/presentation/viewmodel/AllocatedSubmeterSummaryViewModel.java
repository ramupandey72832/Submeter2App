package com.submeter.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rrallutilitylib.util.DateUtils;
import com.submeter.commonlib.dto.BillDTO;
import com.submeter.commonlib.dto.MeterReadingDTO;
import com.submeter.commonlib.dto.RoomDTO;
import com.submeter.commonlib.dto.SubmeterAllocationDTO;
import com.submeter.commonlib.dto.SubmeterAllocationSummaryDTO;
import com.submeter.commonlib.dto.SubmeterDTO;
import com.submeter.commonlib.dto.TenancyDTO;
import com.submeter.commonlib.dto.TenantDTO;
import com.submeter.commonlib.response.OperationResult;
import com.submeter.service.BillService;
import com.submeter.service.MeterReadingService;
import com.submeter.service.RoomService;
import com.submeter.service.ServiceManager;
import com.submeter.service.SubmeterAllocationService;
import com.submeter.service.SubmeterService;
import com.submeter.service.TenancyService;
import com.submeter.service.TenantService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AllocatedSubmeterSummaryViewModel  extends ViewModel {
    private final SubmeterService submeterService;
    private final RoomService roomService;
    private final TenantService tenantService;
    private final TenancyService tenancyService;
    private final SubmeterAllocationService submeterAllocationService;
    private final MeterReadingService meterReadingService;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<SubmeterAllocationSummaryDTO>> submeterAllocationSummaryDTOMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> toastMessageLiveData = new MutableLiveData<>();


    public LiveData<List<SubmeterAllocationSummaryDTO>> getSubmeterAllocationSummaryLiveData() {
        return submeterAllocationSummaryDTOMutableLiveData;
    }

    public LiveData<String> getToastMessageLiveData() {
        return toastMessageLiveData;
    }

    public AllocatedSubmeterSummaryViewModel(){
        this.submeterAllocationService = ServiceManager.getSubmeterAllocationService();
        this.tenancyService = ServiceManager.getTenancyService();
        this.tenantService = ServiceManager.getTenantService();
        this.roomService = ServiceManager.getRoomService();
        this.submeterService = ServiceManager.getSubmeterService();
        this.meterReadingService = ServiceManager.getMeterReadingService();
    }

    public AllocatedSubmeterSummaryViewModel(SubmeterAllocationService submeterAllocationService,
                                             TenancyService tenancyService, TenantService tenantService,
                                             RoomService roomService, SubmeterService submeterService,
                                             MeterReadingService meterReadingService) {

        this.submeterAllocationService = submeterAllocationService;
        this.tenancyService = tenancyService;
        this.tenantService = tenantService;
        this.roomService = roomService;
        this.submeterService = submeterService;
        this.meterReadingService = meterReadingService;
    }


    // --- UI Actions ---

    public void loadAllocatedSubmeterSummariessss() {


        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                OperationResult<List<SubmeterAllocationDTO>> result = submeterAllocationService.getAll();
                // Todo : get all the submeter allocation table , and get the room details ( like Room Number , Type )
                // Todo : use Room id to find the active tenant Name or else use the default user ( TENANT NAME)
                // Todo: use meter id to get the latest reading value and reading date ( Latest Reading , Date , Meter Serial)


            } catch (Exception e) {
                String msg = "Database Error while fetching bills: " + e.getMessage();

            } finally {

            }
        });
    }

    public void loadAllocatedSubmeterSummaries() {
        executorService.execute(() -> {
            try {
                // 1. Fetch all submeter allocations
                OperationResult<List<SubmeterAllocationDTO>> allocationResult = submeterAllocationService.getAllActiveAllocation();

                if (allocationResult == null || !allocationResult.isSuccess() || allocationResult.getData() == null) {
                    toastMessageLiveData.postValue("Failed to fetch submeter allocations.");
                    submeterAllocationSummaryDTOMutableLiveData.postValue(Collections.emptyList());
                    return;
                }

                List<SubmeterAllocationDTO> allocations = allocationResult.getData();
                List<SubmeterAllocationSummaryDTO> summaryList = new ArrayList<>();

                for (SubmeterAllocationDTO allocation : allocations) {
                    SubmeterAllocationSummaryDTO summary = new SubmeterAllocationSummaryDTO();

                    // --- 2. Fetch Room Details (Room Number, Type) ---
                    try {
                        OperationResult<RoomDTO> roomResult = roomService.getRoomById(allocation.getRoomId());
                        if (roomResult != null && roomResult.isSuccess() && roomResult.getData() != null) {
                            RoomDTO room = roomResult.getData();
                            summary.setRoomNumber(room.getRoomNumber());
                            summary.setRoomType(room.getRoomType());
                        }
                    } catch (Exception e) {
                        // Fallback defaults if room fetch fails
                        summary.setRoomNumber("N/A");
                        summary.setRoomType("Standard");
                    }

                    // --- 3. Find Active Tenant Name ---
                    try {
                        // Default to Vacant if no active tenancy is found
//                        summary.setTenantName("Vacant");

                        // Example lookup via tenancyService / tenantService (adjust method names to match your service API)
                        OperationResult<TenancyDTO> activeTenancy = tenancyService.getActiveTenancyByRoomId(allocation.getRoomId());
                        if (activeTenancy != null && activeTenancy.isSuccess() && activeTenancy.getData() != null) {
                            OperationResult<TenantDTO> tenantResult = tenantService.getByTenantId(activeTenancy.getData().getTenantId());
                            if (tenantResult != null && tenantResult.isSuccess() && tenantResult.getData() != null) {
                                summary.setTenantName(tenantResult.getData().getName());
                            }
                        }else{
                            summary.setTenantName(tenantService.getDefaultTenant().getData().getName());
                        }
                    } catch (Exception e) {
                        summary.setTenantName("Vacant");
                    }

                    // --- 4. Fetch Meter Serial, Latest Reading Value & Date ---
                    try {
                        // Get Submeter Serial Number
                         OperationResult<SubmeterDTO> submeterResult = submeterService.getById(allocation.getMeterId());
                         if (submeterResult != null && submeterResult.isSuccess() && submeterResult.getData() != null) {
                             summary.setSubmeterSerial(submeterResult.getData().getMeterSerialNumber());
                         }

                        // Get Latest Reading for this meter
                         OperationResult<MeterReadingDTO> latestReading = meterReadingService.getLatestByMeterId(allocation.getMeterId());
                         if (latestReading != null && latestReading.isSuccess() && latestReading.getData() != null) {
                             // Sort or pick the latest reading based on date or ID
                             summary.setLatestReading(latestReading.getData().getReadingValue());
                             summary.setReadingDate(latestReading.getData().getDate());
                         } else {
                             summary.setLatestReading(0);
                             summary.setReadingDate("-");
                         }
                    } catch (Exception e) {
                        summary.setSubmeterSerial("N/A");
                        summary.setLatestReading(0);
                        summary.setReadingDate("-");
                    }

                    summaryList.add(summary);
                }

                // Post the populated list to LiveData on the main thread
                submeterAllocationSummaryDTOMutableLiveData.postValue(summaryList);

            } catch (Exception e) {
                String msg = "Database Error while fetching summaries: " + e.getMessage();
                toastMessageLiveData.postValue(msg);
                submeterAllocationSummaryDTOMutableLiveData.postValue(Collections.emptyList());
            }
        });
    }

}