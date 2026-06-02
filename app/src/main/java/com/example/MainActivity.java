package com.example;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.data.DatabaseHelper;
import com.example.data.TransactionItem;
import com.example.ui.CategoryHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    // View States
    private String currentScreen = "DASHBOARD"; // DASHBOARD, LEDGER, STATS
    private String ledgerTypeFilter = "সব"; // সব, INCOME, EXPENSE
    private String ledgerCategoryFilter = "সব";
    private String ledgerSearchQuery = "";

    // Form Overlay States
    private TransactionItem editingTransaction = null;
    private String formSelectedCategory = "অন্যান্য";
    private long formSelectedDateMillis = System.currentTimeMillis();

    // UI Widgets Home
    private LinearLayout viewDashboard;
    private LinearLayout viewLedger;
    private LinearLayout viewStats;
    private FrameLayout layoutFormOverlay;
    private ExtendedFloatingActionButton fabAdd;
    private BottomNavigationView bottomNavigation;

    // Dashboard Widgets
    private TextView txtCurrentBalance;
    private TextView txtBalanceStatus;
    private TextView txtTotalIncome;
    private TextView txtTotalExpense;
    private LinearProgressIndicator progressBudgetBar;
    private TextView txtBudgetRatio;
    private TextView txtBudgetTip;
    private LinearLayout layoutDashboardTransactions;
    private LinearLayout layoutDashboardEmpty;

    // Ledger Widgets
    private EditText edtLedgerSearch;
    private Button btnFilterAll;
    private Button btnFilterIncome;
    private Button btnFilterExpense;
    private LinearLayout layoutLedgerCategoryChips;
    private TextView txtLedgerCount;
    private LinearLayout layoutLedgerTransactions;
    private LinearLayout layoutLedgerEmpty;

    // Statistics Widgets
    private LinearLayout layoutStatsEmpty;
    private MaterialCardView cardStatsContainer;
    private LinearLayout layoutStatsCategories;
    private MaterialCardView cardStatsTip;
    private TextView txtStatsAdvisory;

    // Form Widgets
    private TextView txtFormTitle;
    private EditText edtFormTitle;
    private EditText edtFormAmount;
    private RadioGroup radioGroupType;
    private RadioButton radioIncome;
    private RadioButton radioExpense;
    private LinearLayout layoutFormCategoryGrid;
    private MaterialCardView btnFormDatePicker;
    private TextView txtFormDate;
    private EditText edtFormNote;
    private Button btnFormSave;
    private androidx.appcompat.widget.Toolbar formToolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        dbHelper = new DatabaseHelper(this);

        // Bind main views
        viewDashboard = findViewById(R.id.viewDashboard);
        viewLedger = findViewById(R.id.viewLedger);
        viewStats = findViewById(R.id.viewStats);
        layoutFormOverlay = findViewById(R.id.layoutFormOverlay);
        fabAdd = findViewById(R.id.fabAdd);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Bind Toolbar clear all
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ImageView imgDeleteAll = findViewById(android.R.id.copy); // Fallback reference or dynamic binding, wait, let's look at menu items
        // Let's configure custom delete icon in toolbar programmatically or via option menu!
        
        // Bind Dashboard elements
        txtCurrentBalance = findViewById(R.id.txtCurrentBalance);
        txtBalanceStatus = findViewById(R.id.txtBalanceStatus);
        txtTotalIncome = findViewById(R.id.txtTotalIncome);
        txtTotalExpense = findViewById(R.id.txtTotalExpense);
        progressBudgetBar = findViewById(R.id.progressBudgetBar);
        txtBudgetRatio = findViewById(R.id.txtBudgetRatio);
        txtBudgetTip = findViewById(R.id.txtBudgetTip);
        layoutDashboardTransactions = findViewById(R.id.layoutDashboardTransactions);
        layoutDashboardEmpty = findViewById(R.id.layoutDashboardEmpty);

        // Bind Ledger elements
        edtLedgerSearch = findViewById(R.id.edtLedgerSearch);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterIncome = findViewById(R.id.btnFilterIncome);
        btnFilterExpense = findViewById(R.id.btnFilterExpense);
        layoutLedgerCategoryChips = findViewById(R.id.layoutLedgerCategoryChips);
        txtLedgerCount = findViewById(R.id.txtLedgerCount);
        layoutLedgerTransactions = findViewById(R.id.layoutLedgerTransactions);
        layoutLedgerEmpty = findViewById(R.id.layoutLedgerEmpty);

        // Bind Stats elements
        layoutStatsEmpty = findViewById(R.id.layoutStatsEmpty);
        cardStatsContainer = findViewById(R.id.cardStatsContainer);
        layoutStatsCategories = findViewById(R.id.layoutStatsCategories);
        cardStatsTip = findViewById(R.id.cardStatsTip);
        txtStatsAdvisory = findViewById(R.id.txtStatsAdvisory);

        // Bind Form Overlay elements
        formToolbar = findViewById(R.id.formToolbar);
        txtFormTitle = findViewById(R.id.txtFormTitle);
        edtFormTitle = findViewById(R.id.edtFormTitle);
        edtFormAmount = findViewById(R.id.edtFormAmount);
        radioGroupType = findViewById(R.id.radioGroupType);
        radioIncome = findViewById(R.id.radioIncome);
        radioExpense = findViewById(R.id.radioExpense);
        layoutFormCategoryGrid = findViewById(R.id.layoutFormCategoryGrid);
        btnFormDatePicker = findViewById(R.id.btnFormDatePicker);
        txtFormDate = findViewById(R.id.txtFormDate);
        edtFormNote = findViewById(R.id.edtFormNote);
        btnFormSave = findViewById(R.id.btnFormSave);

        // Bottom Navigation switching layout controller
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_dashboard) {
                    navigateTo("DASHBOARD");
                    return true;
                } else if (itemId == R.id.nav_ledger) {
                    navigateTo("LEDGER");
                    return true;
                } else if (itemId == R.id.nav_stats) {
                    navigateTo("STATS");
                    return true;
                }
                return false;
            }
        });

        // Dashboard see all click handler
        Button btnDashboardSeeAll = findViewById(R.id.btnDashboardSeeAll);
        btnDashboardSeeAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomNavigation.setSelectedItemId(R.id.nav_ledger);
                navigateTo("LEDGER");
            }
        });

        // FAB show overlay logic
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddEditForm(null);
            }
        });

        // Form cancel/back logic
        formToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeFormOverlay();
            }
        });

        // Form Datepicker dialog setup
        btnFormDatePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        // Form save entry save logic
        btnFormSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveFormEntry();
            }
        });

        // Search engine listener
        edtLedgerSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ledgerSearchQuery = s.toString();
                refreshLedgerList();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Ledger filtering buttons
        btnFilterAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setLedgerTypeFilter("সব");
            }
        });
        btnFilterIncome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setLedgerTypeFilter("INCOME");
            }
        });
        btnFilterExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setLedgerTypeFilter("EXPENSE");
            }
        });

        // Initialize Category filters programmatically (as horizontal chips)
        populateLedgerCategoryChips();

        // Custom Title action bar "delete sweep" trigger
        ImageView btnToolbarSweep = new ImageView(this);
        btnToolbarSweep.setImageResource(android.R.drawable.ic_menu_delete);
        btnToolbarSweep.setColorFilter(Color.parseColor("#C62828"));
        btnToolbarSweep.setPadding(12, 12, 12, 12);
        btnToolbarSweep.setClickable(true);
        btnToolbarSweep.setFocusable(true);
        btnToolbarSweep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteAllConfirmation();
            }
        });

        // Add visual sweep icon directly to toolbar
        toolbar.addView(btnToolbarSweep, new androidx.appcompat.widget.Toolbar.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.END
        ));

        // Start off at Dashboard
        navigateTo("DASHBOARD");
    }

    // Navigation controller state manager
    private void navigateTo(String screen) {
        currentScreen = screen;
        viewDashboard.setVisibility(screen.equals("DASHBOARD") ? View.VISIBLE : View.GONE);
        viewLedger.setVisibility(screen.equals("LEDGER") ? View.VISIBLE : View.GONE);
        viewStats.setVisibility(screen.equals("STATS") ? View.VISIBLE : View.GONE);

        // Update lists or stats dynamically on change
        if (screen.equals("DASHBOARD")) {
            refreshDashboard();
            fabAdd.setVisibility(View.VISIBLE);
        } else if (screen.equals("LEDGER")) {
            refreshLedgerList();
            fabAdd.setVisibility(View.VISIBLE);
        } else if (screen.equals("STATS")) {
            refreshStats();
            fabAdd.setVisibility(View.GONE);
        }
    }

    // Refresh Dashboard counters and list
    private void refreshDashboard() {
        double totalInc = dbHelper.getTotalIncome();
        double totalExp = dbHelper.getTotalExpense();
        double balance = totalInc - totalExp;

        txtCurrentBalance.setText(formatAmountInBengali(balance));
        txtTotalIncome.setText(formatAmountInBengali(totalInc));
        txtTotalExpense.setText(formatAmountInBengali(totalExp));

        if (balance >= 0) {
            txtBalanceStatus.setText("স্থিতিশীল");
        } else {
            txtBalanceStatus.setText("ঘাটতি");
        }

        // Budget meter math
        double ratio = 0;
        if (totalInc > 0) {
            ratio = Math.min((totalExp / totalInc) * 100, 100);
        }
        progressBudgetBar.setProgress((int) ratio);
        txtBudgetRatio.setText("আয়ের তুলনায় খরচ: " + formatToBengaliDigits(String.format(Locale.US, "%.0f%%", ratio)));

        if (totalInc == 0 && totalExp == 0) {
            txtBudgetTip.setText("কোন হিসাব পাওয়া যায়নি");
            progressBudgetBar.setIndicatorColor(Color.parseColor("#43A047")); // Safe Green Default
        } else if (ratio > 85) {
            txtBudgetTip.setText("⚠️ এখনই খরচ কমানো প্রয়োজন!");
            progressBudgetBar.setIndicatorColor(Color.parseColor("#E53935")); // Critical Red
        } else if (ratio > 60) {
            txtBudgetTip.setText("সতর্ক থাকুন, খরচ বাড়ছে।");
            progressBudgetBar.setIndicatorColor(Color.parseColor("#FFA726")); // Amber warning
        } else {
            txtBudgetTip.setText("✅ সুরক্ষিত ও দারুণ বাজেট নিয়ন্ত্রণ!");
            progressBudgetBar.setIndicatorColor(Color.parseColor("#43A047")); // Safe Green
        }

        // Load 5 recent transactions
        List<TransactionItem> allList = dbHelper.getAllTransactions();
        layoutDashboardTransactions.removeAllViews();

        if (allList.isEmpty()) {
            layoutDashboardEmpty.setVisibility(View.VISIBLE);
        } else {
            layoutDashboardEmpty.setVisibility(View.GONE);
            int showCount = Math.min(allList.size(), 5);
            for (int i = 0; i < showCount; i++) {
                TransactionItem item = allList.get(i);
                View row = createTransactionView(item);
                layoutDashboardTransactions.addView(row);
            }
        }
    }

    // Create a dynamic row representing standard item layout
    private View createTransactionView(final TransactionItem item) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View view = inflater.inflate(R.layout.item_transaction, null);

        MaterialCardView itemCard = (MaterialCardView) view;
        FrameLayout imgCategoryBox = view.findViewById(R.id.imgCategoryBox);
        ImageView imgCategoryIcon = view.findViewById(R.id.imgCategoryIcon);
        TextView txtItemTitle = view.findViewById(R.id.txtItemTitle);
        TextView txtItemCategory = view.findViewById(R.id.txtItemCategory);
        TextView txtItemDate = view.findViewById(R.id.txtItemDate);
        TextView txtItemAmount = view.findViewById(R.id.txtItemAmount);
        TextView txtItemType = view.findViewById(R.id.txtItemType);

        CategoryHelper.CategoryInfo catInfo = CategoryHelper.getCategoryInfo(item.getCategory());

        // Dynamic branding
        imgCategoryIcon.setImageResource(catInfo.getIconRes());
        imgCategoryIcon.setColorFilter(catInfo.getColor());
        // set dynamic box color translucent
        imgCategoryBox.setBackgroundColor(alterColorAlpha(catInfo.getColor(), 40));

        txtItemTitle.setText(item.getTitle());
        txtItemCategory.setText(item.getCategory());
        txtItemCategory.setTextColor(catInfo.getColor());
        txtItemDate.setText("• " + formatLongToDate(item.getDate()));

        boolean isIncome = item.getType().equals("INCOME");
        if (isIncome) {
            txtItemAmount.setText("+ " + formatAmountInBengali(item.getAmount()));
            txtItemAmount.setTextColor(Color.parseColor("#2E7D32"));
            txtItemType.setText("জমাকৃত");
            txtItemType.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            txtItemAmount.setText("- " + formatAmountInBengali(item.getAmount()));
            txtItemAmount.setTextColor(Color.parseColor("#C62828"));
            txtItemType.setText("খরচ");
            txtItemType.setTextColor(Color.parseColor("#C62828"));
        }

        // Tap visual detail dialog trigger
        itemCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDetailModal(item);
            }
        });

        return view;
    }

    // Helper method to support translucent dynamic categories
    private int alterColorAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    // Open detail dialog representing selected transaction details
    private void showDetailModal(final TransactionItem item) {
        CategoryHelper.CategoryInfo catInfo = CategoryHelper.getCategoryInfo(item.getCategory());

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // Construct customized title with category visual colored marker
        LinearLayout titleLayout = new LinearLayout(this);
        titleLayout.setOrientation(LinearLayout.HORIZONTAL);
        titleLayout.setPadding(40, 40, 40, 20);
        titleLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

        ImageView titleIcon = new ImageView(this);
        titleIcon.setImageResource(catInfo.getIconRes());
        titleIcon.setColorFilter(catInfo.getColor());
        titleLayout.addView(titleIcon, new LinearLayout.LayoutParams(60, 60));

        TextView titleText = new TextView(this);
        titleText.setText(item.getTitle());
        titleText.setTextSize(18);
        titleText.setPadding(20, 0, 0, 0);
        titleText.setTextColor(Color.parseColor("#222222"));
        titleText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleText.setMaxLines(1);
        titleLayout.addView(titleText);

        builder.setCustomTitle(titleLayout);

        // Build elegant custom body details text components
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(50, 20, 50, 20);

        // Format and generate details
        addDetailRow(contentLayout, "পরিমাণ: ", formatAmountInBengali(item.getAmount()), item.getType().equals("INCOME") ? "#2E7D32" : "#C62828", true);
        addDetailRow(contentLayout, "লেনদেনের ধরন: ", item.getType().equals("INCOME") ? "আয় / জমা" : "ব্যয় / খরচ", item.getType().equals("INCOME") ? "#2E7D32" : "#C62828", false);
        addDetailRow(contentLayout, "ক্যাটাগরি বা শ্রেণী: ", item.getCategory(), "#333333", false);
        addDetailRow(contentLayout, "তারিখ: ", formatLongToDate(item.getDate()), "#333333", false);

        if (item.getNote() != null && !item.getNote().trim().isEmpty()) {
            TextView noteHeading = new TextView(this);
            noteHeading.setText("অতিরিক্ত বিবরণ / নোট:");
            noteHeading.setPadding(0, 16, 0, 4);
            noteHeading.setTextSize(12);
            noteHeading.setTextColor(Color.parseColor("#757575"));
            contentLayout.addView(noteHeading);

            TextView noteText = new TextView(this);
            noteText.setText(item.getNote());
            noteText.setPadding(16, 16, 16, 16);
            noteText.setBackgroundColor(Color.parseColor("#F1F1F4"));
            noteText.setTextColor(Color.parseColor("#444444"));
            noteText.setTextSize(13);
            contentLayout.addView(noteText);
        }

        builder.setView(contentLayout);

        builder.setPositiveButton("সংশোধন (সম্পাদনা)", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                showAddEditForm(item);
            }
        });

        builder.setNegativeButton("ডিলিট করুন", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dbHelper.deleteTransaction(item.getId());
                Toast.makeText(MainActivity.this, "লেনদেন সফলভাবে ডিলিট করা হয়েছে!", Toast.LENGTH_SHORT).show();
                navigateTo(currentScreen); // Refresh present view context
            }
        });

        builder.setNeutralButton("বাতিল", null);

        builder.show();
    }

    private void addDetailRow(LinearLayout parent, String title, String value, String colorHex, boolean isBold) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 8, 0, 8);

        TextView label = new TextView(this);
        label.setText(title);
        label.setTextColor(Color.parseColor("#555555"));
        label.setTextSize(13);
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView val = new TextView(this);
        val.setText(value);
        val.setTextColor(Color.parseColor(colorHex));
        val.setTextSize(13);
        if (isBold) {
            val.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        row.addView(val);

        parent.addView(row);
    }

    // Refresh LEDGER log transactions with filters applied
    private void refreshLedgerList() {
        List<TransactionItem> allList = dbHelper.getAllTransactions();
        List<TransactionItem> filtered = new ArrayList<>();

        for (TransactionItem item : allList) {
            // Apply text queries
            boolean matchesSearch = ledgerSearchQuery.isEmpty() ||
                    item.getTitle().toLowerCase().contains(ledgerSearchQuery.toLowerCase()) ||
                    item.getNote().toLowerCase().contains(ledgerSearchQuery.toLowerCase());

            // Apply type filters
            boolean matchesType = ledgerTypeFilter.equals("সব") || item.getType().equals(ledgerTypeFilter);

            // Apply category filters
            boolean matchesCategory = ledgerCategoryFilter.equals("সব") || item.getCategory().equals(ledgerCategoryFilter);

            if (matchesSearch && matchesType && matchesCategory) {
                filtered.add(item);
            }
        }

        layoutLedgerTransactions.removeAllViews();
        txtLedgerCount.setText("মোট হিসাব পাওয়া গেছে: " + formatToBengaliDigits(String.valueOf(filtered.size())) + " টি");

        if (filtered.isEmpty()) {
            layoutLedgerEmpty.setVisibility(View.VISIBLE);
        } else {
            layoutLedgerEmpty.setVisibility(View.GONE);
            for (TransactionItem item : filtered) {
                layoutLedgerTransactions.addView(createTransactionView(item));
            }
        }
    }

    private void setLedgerTypeFilter(String filter) {
        ledgerTypeFilter = filter;
        btnFilterAll.setTextColor(Color.parseColor(filter.equals("সব") ? "#FFFFFF" : "#1E3C72"));
        btnFilterAll.setBackgroundColor(Color.parseColor(filter.equals("সব") ? "#1E3C72" : "#F0F0F5"));

        btnFilterIncome.setTextColor(Color.parseColor(filter.equals("INCOME") ? "#FFFFFF" : "#2E7D32"));
        btnFilterIncome.setBackgroundColor(Color.parseColor(filter.equals("INCOME") ? "#2E7D32" : "#F1FAEE"));

        btnFilterExpense.setTextColor(Color.parseColor(filter.equals("EXPENSE") ? "#FFFFFF" : "#C62828"));
        btnFilterExpense.setBackgroundColor(Color.parseColor(filter.equals("EXPENSE") ? "#C62828" : "#FFF0F0"));

        refreshLedgerList();
    }

    // Generate dynamic quick horizontal filter chips at the ledger tab
    private void populateLedgerCategoryChips() {
        layoutLedgerCategoryChips.removeAllViews();

        List<String> list = new ArrayList<>();
        list.add("সব");
        for (CategoryHelper.CategoryInfo info : CategoryHelper.getCategories()) {
            list.add(info.getName());
        }

        for (final String catName : list) {
            final MaterialCardView chip = new MaterialCardView(this);
            chip.setCardElevation(0);
            chip.setRadius(24);
            chip.setStrokeWidth(0);

            TextView txt = new TextView(this);
            txt.setText(catName);
            txt.setTextSize(12);
            txt.setPadding(32, 16, 32, 16);
            chip.addView(txt);

            // Set layout margins
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, 12, 0);
            chip.setLayoutParams(lp);

            // Highlights
            boolean isSelected = ledgerCategoryFilter.equals(catName);
            chip.setCardBackgroundColor(Color.parseColor(isSelected ? "#1E3C72" : "#EAEEF3"));
            txt.setTextColor(Color.parseColor(isSelected ? "#FFFFFF" : "#555555"));

            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ledgerCategoryFilter = catName;
                    populateLedgerCategoryChips(); // Redraw selection status
                    refreshLedgerList();
                }
            });

            layoutLedgerCategoryChips.addView(chip);
        }
    }

    // Refresh visual category analytics on Stats tab
    private void refreshStats() {
        List<TransactionItem> all = dbHelper.getAllTransactions();
        List<TransactionItem> expensesOnly = new ArrayList<>();
        double totalExpense = 0;

        for (TransactionItem item : all) {
            if (item.getType().equals("EXPENSE")) {
                expensesOnly.add(item);
                totalExpense += item.getAmount();
            }
        }

        if (expensesOnly.isEmpty()) {
            layoutStatsEmpty.setVisibility(View.VISIBLE);
            cardStatsContainer.setVisibility(View.GONE);
            cardStatsTip.setVisibility(View.GONE);
            return;
        }

        layoutStatsEmpty.setVisibility(View.GONE);
        cardStatsContainer.setVisibility(View.VISIBLE);
        cardStatsTip.setVisibility(View.VISIBLE);

        // Grouping logic in pure Java
        Map<String, Double> grouping = new HashMap<>();
        for (TransactionItem tx : expensesOnly) {
            Double val = grouping.get(tx.getCategory());
            if (val == null) {
                grouping.put(tx.getCategory(), tx.getAmount());
            } else {
                grouping.put(tx.getCategory(), val + tx.getAmount());
            }
        }

        layoutStatsCategories.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        String highestSpentCategory = "";
        double maxExpense = 0;

        for (Map.Entry<String, Double> entry : grouping.entrySet()) {
            String catName = entry.getKey();
            Double amount = entry.getValue();

            if (amount > maxExpense) {
                maxExpense = amount;
                highestSpentCategory = catName;
            }

            View row = inflater.inflate(R.layout.item_stats_bar, null);
            ImageView imgStatsIcon = row.findViewById(R.id.imgStatsIcon);
            TextView txtStatsCategory = row.findViewById(R.id.txtStatsCategory);
            TextView txtStatsAmount = row.findViewById(R.id.txtStatsAmount);
            TextView txtStatsRatio = row.findViewById(R.id.txtStatsRatio);
            LinearProgressIndicator progressStatsBar = row.findViewById(R.id.progressStatsBar);

            CategoryHelper.CategoryInfo info = CategoryHelper.getCategoryInfo(catName);
            imgStatsIcon.setImageResource(info.getIconRes());
            imgStatsIcon.setColorFilter(info.getColor());

            txtStatsCategory.setText(catName);
            txtStatsAmount.setText(formatAmountInBengali(amount));

            double percent = (amount / totalExpense) * 100;
            String percentText = String.format(Locale.US, "%.1f%%", percent);
            txtStatsRatio.setText(" (" + formatToBengaliDigits(percentText) + ")");

            progressStatsBar.setProgress((int) percent);
            progressStatsBar.setIndicatorColor(info.getColor());

            layoutStatsCategories.addView(row);
        }

        // Dynamically tailor smart financial advisory system
        txtStatsAdvisory.setText("আপনার জমানো তথ্যানুযায়ী, আপনার সবচেয়ে বেশি খরচ হচ্ছে \"" + highestSpentCategory +
                "\" খাতে। এই খাতে খরচ সামান্য কমালে আপনার মাসিক সঞ্চয় উল্লেখযোগ্য পরিমানে বৃদ্ধি পেতে পারে।");
    }

    // Displays Overlay and populates model values
    private void showAddEditForm(TransactionItem item) {
        editingTransaction = item;
        layoutFormOverlay.setVisibility(View.VISIBLE);
        fabAdd.setVisibility(View.GONE);

        if (item == null) {
            // Add Mode
            txtFormTitle.setText("নতুন হিসাব রাখুন");
            edtFormTitle.setText("");
            edtFormAmount.setText("");
            radioIncome.setChecked(true);
            formSelectedCategory = "অন্যান্য";
            formSelectedDateMillis = System.currentTimeMillis();
            edtFormNote.setText("");
        } else {
            // Edit mode
            txtFormTitle.setText("হিসাব সংশোধন");
            edtFormTitle.setText(item.getTitle());
            edtFormAmount.setText(String.format(Locale.US, "%.2f", item.getAmount()));
            if (item.getType().equals("INCOME")) {
                radioIncome.setChecked(true);
            } else {
                radioExpense.setChecked(true);
            }
            formSelectedCategory = item.getCategory();
            formSelectedDateMillis = item.getDate();
            edtFormNote.setText(item.getNote());
        }

        txtFormDate.setText(formatLongToDate(formSelectedDateMillis));
        drawCategoryFormGrid();
    }

    private void closeFormOverlay() {
        layoutFormOverlay.setVisibility(View.GONE);
        navigateTo(currentScreen);
    }

    // Dynamic grid drawings inside form to showcase all available categories cleanly
    private void drawCategoryFormGrid() {
        layoutFormCategoryGrid.removeAllViews();
        List<CategoryHelper.CategoryInfo> list = CategoryHelper.getCategories();

        LinearLayout currentRow = null;
        for (int i = 0; i < list.size(); i++) {
            if (i % 3 == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                currentRow.setWeightSum(3);
                layoutFormCategoryGrid.addView(currentRow);
            }

            final CategoryHelper.CategoryInfo cat = list.get(i);

            final MaterialCardView card = new MaterialCardView(this);
            card.setCardElevation(0);
            card.setRadius(10);
            card.setStrokeWidth(1);

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(android.view.Gravity.CENTER);
            box.setPadding(8, 16, 8, 16);

            ImageView icon = new ImageView(this);
            icon.setImageResource(cat.getIconRes());
            box.addView(icon, new LinearLayout.LayoutParams(40, 40));

            TextView label = new TextView(this);
            label.setText(cat.getName());
            label.setTextSize(10);
            label.setGravity(android.view.Gravity.CENTER);
            label.setPadding(0, 10, 0, 0);
            box.addView(label);

            card.addView(box);

            // Style selected category
            boolean isSelected = formSelectedCategory.equals(cat.getName());
            if (isSelected) {
                card.setStrokeColor(cat.getColor());
                card.setCardBackgroundColor(alterColorAlpha(cat.getColor(), 35));
                icon.setColorFilter(cat.getColor());
                label.setTextColor(cat.getColor());
                label.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                card.setStrokeColor(Color.parseColor("#DDDDDD"));
                card.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
                icon.setColorFilter(Color.parseColor("#666666"));
                label.setTextColor(Color.parseColor("#666666"));
            }

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            lp.setMargins(6, 6, 6, 6);
            card.setLayoutParams(lp);

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    formSelectedCategory = cat.getName();
                    drawCategoryFormGrid(); // redraw highlighted state
                }
            });

            if (currentRow != null) {
                currentRow.addView(card);
            }
        }
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(formSelectedDateMillis);

        DatePickerDialog dialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                        Calendar resCalendar = Calendar.getInstance();
                        resCalendar.set(year, month, dayOfMonth);
                        formSelectedDateMillis = resCalendar.getTimeInMillis();
                        txtFormDate.setText(formatLongToDate(formSelectedDateMillis));
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    // Insert or update transaction row on primary save action trigger
    private void saveFormEntry() {
        String title = edtFormTitle.getText().toString().trim();
        String amountInput = edtFormAmount.getText().toString().trim();
        String note = edtFormNote.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "অনুগ্রহ করে বিবরণের শিরোনাম প্রদান করুন!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amountInput.isEmpty()) {
            Toast.makeText(this, "অনুগ্রহ করে জমার হিসাবের পরিমাণ দিন!", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountInput);
            if (amount <= 0) {
                Toast.makeText(this, "পরিমাণ অবশ্যই ০ থেকে বেশি হতে হবে!", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "অনুগ্রহ করে সঠিক সংখ্যা ব্যবহার করুন!", Toast.LENGTH_SHORT).show();
            return;
        }

        String typeStr = "EXPENSE";
        if (radioIncome.isChecked()) {
            typeStr = "INCOME";
        }

        boolean outcome;
        if (editingTransaction == null) {
            // New Addition
            outcome = dbHelper.insertTransaction(title, amount, typeStr, formSelectedCategory, formSelectedDateMillis, note);
            if (outcome) {
                Toast.makeText(this, "হিসাবটি সফলভাবে সংরক্ষণ করা হয়েছে!", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Legacy correction
            outcome = dbHelper.updateTransaction(editingTransaction.getId(), title, amount, typeStr, formSelectedCategory, formSelectedDateMillis, note);
            if (outcome) {
                Toast.makeText(this, "হিসাবটি সফলভাবে সংশোধন করা হয়েছে!", Toast.LENGTH_SHORT).show();
            }
        }

        if (outcome) {
            closeFormOverlay();
        } else {
            Toast.makeText(this, "সংরক্ষণ করতে কোডের ত্রুটি হয়েছে, অনুগ্রহ করে আবার চেষ্টা করুন।", Toast.LENGTH_LONG).show();
        }
    }

    private void showDeleteAllConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("সব ডেটা সতর্কীকরণ");
        builder.setMessage("আপনি কি নিশ্চিতভাবে সব জমানো হিসাবের খাতা মুছে ফেলতে চান? এটি আর ফিরিয়ে আনা যাবে না।");
        builder.setPositiveButton("হ্যাঁ, সব মুছুন", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dbHelper.deleteAllTransactions();
                refreshDashboard();
                refreshLedgerList();
                refreshStats();
                Toast.makeText(MainActivity.this, "সব ডেটা পরিষ্কার করা হয়েছে!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("বাতিল", null);
        builder.show();
    }

    // --- Localization Converters strictly matching Bengali layout specs ---
    private String formatAmountInBengali(double amount) {
        String numStr = String.format(Locale.US, "%,.2f", amount);
        return "৳ " + formatToBengaliDigits(numStr);
    }

    private String formatToBengaliDigits(String input) {
        char[] englishDigits = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
        char[] bengaliDigits = {'০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'};
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            boolean replaced = false;
            for (int k = 0; k < 10; k++) {
                if (c == englishDigits[k]) {
                    builder.append(bengaliDigits[k]);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    private String formatLongToDate(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, yyyy", Locale.US);
        String engDate = sdf.format(new Date(millis));
        String result = formatToBengaliDigits(engDate);

        return result
                .replace("Jan", "জানুয়ারি")
                .replace("Feb", "ফেব্রুয়ারি")
                .replace("Mar", "মার্চ")
                .replace("Apr", "এপ্রিল")
                .replace("May", "মে")
                .replace("Jun", "জুন")
                .replace("Jul", "জুলাই")
                .replace("Aug", "আগস্ট")
                .replace("Sep", "সেপ্টেম্বর")
                .replace("Oct", "অক্টোবর")
                .replace("Nov", "নভেম্বর")
                .replace("Dec", "ডিসেম্বর");
    }

    // Helper conversion sp to absolute pixels
    private float sp(float value) {
        return value * getResources().getDisplayMetrics().scaledDensity;
    }
}
