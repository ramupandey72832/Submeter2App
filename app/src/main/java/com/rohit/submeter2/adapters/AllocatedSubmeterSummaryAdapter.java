package com.rohit.submeter2.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rrallutilitylib.util.DateUtils;
import com.rohit.submeter2.R;
import com.rohit.submeter2.databinding.AllocatedSubmeterSummaryItemBinding;
import com.rohit.submeter2.databinding.BillItemBinding;
import com.submeter.commonlib.dto.SubmeterAllocationSummaryDTO;

import java.util.List;

public class AllocatedSubmeterSummaryAdapter extends RecyclerView.Adapter<AllocatedSubmeterSummaryAdapter.AllocatedSubmeterSummaryAdapterViewHolder> {

    private List<SubmeterAllocationSummaryDTO> submeterAllocationSummaryDTOList;

    public AllocatedSubmeterSummaryAdapter(List<SubmeterAllocationSummaryDTO> submeterAllocationSummaryDTOList) {
        this.submeterAllocationSummaryDTOList = submeterAllocationSummaryDTOList;
    }

    public void updateData(List<SubmeterAllocationSummaryDTO> submeterAllocationSummaryDTOList) {
        this.submeterAllocationSummaryDTOList = submeterAllocationSummaryDTOList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AllocatedSubmeterSummaryAdapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        AllocatedSubmeterSummaryItemBinding binding = AllocatedSubmeterSummaryItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new AllocatedSubmeterSummaryAdapterViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AllocatedSubmeterSummaryAdapterViewHolder holder, int position) {
        SubmeterAllocationSummaryDTO item = submeterAllocationSummaryDTOList.get(position);


        // Bind data to text views safely
        holder.binding.tvRoomNumber.setText("Room " + item.getRoomNumber());
        holder.binding.tvRoomType.setText(item.getRoomType() != null ? item.getRoomType() : "Standard Room");

        holder.binding.tvSubmeterSerial.setText(item.getSubmeterSerial());
        holder.binding.tvLatestReading.setText(Long.toString(item.getLatestReading()));
        holder.binding.tvReadingUpdatedDate.setText("Updated:  "+ DateUtils.toDisplayFormat(item.getReadingDate()));

        holder.binding.tvTenantName.setText(item.getTenantName());

    }

    @Override
    public int getItemCount() {
        return submeterAllocationSummaryDTOList != null ? submeterAllocationSummaryDTOList.size() : 0;
    }

    public static class AllocatedSubmeterSummaryAdapterViewHolder extends RecyclerView.ViewHolder {
        final  AllocatedSubmeterSummaryItemBinding binding;

        public AllocatedSubmeterSummaryAdapterViewHolder(@NonNull AllocatedSubmeterSummaryItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}