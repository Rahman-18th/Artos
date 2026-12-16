package com.java.kalkulatorkeuangan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.java.kalkulatorkeuangan.utils.CategoryUtils;
import com.java.kalkulatorkeuangan.utils.CurrencyUtils;
import com.java.kalkulatorkeuangan.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_TRANSACTION = 1;

    private final List<RiwayatListItem> riwayatListItems = new ArrayList<>();
    private OnTransactionClickListener onTransactionClickListener;

    public interface OnTransactionClickListener {
        void onTransactionClick(Transaction transaction);
    }

    public TransactionAdapter(List<Transaction> transactionList) {
        buildGroupedItems(transactionList);
    }

    public void setOnTransactionClickListener(OnTransactionClickListener listener) {
        this.onTransactionClickListener = listener;
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDateHeader;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDateHeader = itemView.findViewById(R.id.tvDateHeader);
        }
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        ImageView ivTransactionIcon;
        TextView tvNote, tvDate, tvCategory, tvAmount;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivTransactionIcon = itemView.findViewById(R.id.ivTransactionIcon);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }

    @Override
    public int getItemViewType(int position) {
        return riwayatListItems.get(position).viewType;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (viewType == VIEW_TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_transaction_date_header, parent, false);
            return new HeaderViewHolder(view);
        }

        View view = inflater.inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        RiwayatListItem item = riwayatListItems.get(position);

        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).tvDateHeader.setText(item.headerText);
            return;
        }

        TransactionViewHolder transactionHolder = (TransactionViewHolder) holder;
        Transaction transaction = item.transaction;
        String category = safeText(transaction.getCategory(), CategoryUtils.CATEGORY_LAINNYA);
        String note = safeText(transaction.getNote(), category);
        boolean isIncome = CategoryUtils.TYPE_PEMASUKAN.equalsIgnoreCase(transaction.getType());

        transactionHolder.ivTransactionIcon.setImageResource(
                CategoryUtils.getTransactionIconRes(category, transaction.getType())
        );
        transactionHolder.tvNote.setText(note);
        transactionHolder.tvCategory.setText(category);
        transactionHolder.tvDate.setText(transaction.getDate());
        transactionHolder.tvDate.setVisibility(View.GONE);
        transactionHolder.tvAmount.setText(
                CurrencyUtils.formatSignedTransaction(transaction.getAmount(), isIncome)
        );
        transactionHolder.tvAmount.setTextColor(isIncome ? 0xFF306D29 : 0xFFB3261E);
        transactionHolder.itemView.setOnClickListener(v -> {
            if (onTransactionClickListener != null) {
                onTransactionClickListener.onTransactionClick(transaction);
            }
        });
    }

    @Override
    public int getItemCount() {
        return riwayatListItems.size();
    }

    private void buildGroupedItems(List<Transaction> transactionList) {
        String currentDateKey = "";

        for (Transaction transaction : transactionList) {
            DateUtils.ParsedDate parsedDate = DateUtils.parseDate(transaction.getDate());
            String dateKey = parsedDate.valid ? parsedDate.toIso() : "invalid";

            if (!dateKey.equals(currentDateKey)) {
                currentDateKey = dateKey;
                riwayatListItems.add(RiwayatListItem.header(DateUtils.formatGroupHeader(parsedDate)));
            }

            riwayatListItems.add(RiwayatListItem.transaction(transaction));
        }
    }

    private String safeText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private static class RiwayatListItem {
        int viewType;
        String headerText;
        Transaction transaction;

        static RiwayatListItem header(String headerText) {
            RiwayatListItem item = new RiwayatListItem();
            item.viewType = VIEW_TYPE_HEADER;
            item.headerText = headerText;
            return item;
        }

        static RiwayatListItem transaction(Transaction transaction) {
            RiwayatListItem item = new RiwayatListItem();
            item.viewType = VIEW_TYPE_TRANSACTION;
            item.transaction = transaction;
            return item;
        }
    }
}
