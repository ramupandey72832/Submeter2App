package com.rohit.submeter2;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.rohit.submeter2.adapters.AllocatedSubmeterSummaryAdapter;
import com.rohit.submeter2.databinding.FragmentAllocatedSubmeterSummaryBinding; // Make sure this matches your fragment XML name
import com.submeter.presentation.viewmodel.AllocatedSubmeterSummaryViewModel;
import com.submeter.presentation.viewmodel.SubmeterAllocationViewModel; // Update if your ViewModel package differs

import java.util.ArrayList;

public class AllocatedSubmeterSummaryFragment extends Fragment {

    private FragmentAllocatedSubmeterSummaryBinding binding;
    private AllocatedSubmeterSummaryViewModel viewModel;
    private AllocatedSubmeterSummaryAdapter adapter;

    public AllocatedSubmeterSummaryFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate layout using View Binding
        binding = FragmentAllocatedSubmeterSummaryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(AllocatedSubmeterSummaryViewModel.class);

        // 2. Setup RecyclerView with LayoutManager and Adapter
        binding.rvAllocatedSubmeterSummary.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AllocatedSubmeterSummaryAdapter(new ArrayList<>());
        binding.rvAllocatedSubmeterSummary.setAdapter(adapter);

        // 3. Observe LiveData from ViewModel
        observeViewModelData();

        // 4. Trigger fetch from database/repository if your ViewModel has a load/fetch method
         viewModel.loadAllocatedSubmeterSummaries();
    }

    private void observeViewModelData() {
        // Ensure your ViewModel exposes a LiveData list matching your summary DTO
        // Example: viewModel.getAllocationSummaryListLiveData()
        if (viewModel.getSubmeterAllocationSummaryLiveData() != null) {
            viewModel.getSubmeterAllocationSummaryLiveData().observe(getViewLifecycleOwner(), summaryList -> {
                if (summaryList != null) {
                    adapter.updateData(summaryList);
                }
            });
        }

        // Optional: Observe error or toast messages if needed
        if (viewModel.getToastMessageLiveData() != null) {
            viewModel.getToastMessageLiveData().observe(getViewLifecycleOwner(), message -> {
                if (message != null && !message.isEmpty()) {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Prevent memory leaks by cleaning up binding reference
        binding = null;
    }
}