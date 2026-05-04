package com.namma.santhe.ui.screens.entry

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.namma.santhe.R
import com.namma.santhe.ui.components.CustomerCard
import com.namma.santhe.ui.components.NumericKeypad
import com.namma.santhe.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickEntryScreen(
    onNavigateBack: () -> Unit,
    viewModel: EntryViewModel = hiltViewModel()
) {
    val selectedCustomer by viewModel.selectedCustomer.collectAsStateWithLifecycle()
    val entryAmount by viewModel.entryAmount.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val customerDues by viewModel.customerDues.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var noteText by remember { mutableStateOf("") }
    var showNewCustomerSheet by remember { mutableStateOf(false) }

    // Collect UI events
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.Success -> {
                    noteText = ""
                    snackbarHostState.showSnackbar("Saved! / ಉಳಿಸಲಾಗಿದೆ")
                }
                is UiEvent.Error -> {
                    snackbarHostState.showSnackbar(event.msg)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedCustomer == null)
                            stringResource(R.string.select_customer)
                        else
                            stringResource(R.string.step_amount_entry),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = selectedCustomer,
                transitionSpec = {
                    fadeIn() + slideInHorizontally() togetherWith
                            fadeOut() + slideOutHorizontally()
                },
                label = "entry_step"
            ) { customer ->
                if (customer == null) {
                    // Step 1: Customer Selection
                    CustomerSelectionStep(
                        customers = customers,
                        customerDues = customerDues,
                        searchQuery = searchQuery,
                        onSearchChange = viewModel::onSearchQueryChange,
                        onSelectCustomer = viewModel::selectCustomer,
                        onNewCustomer = { showNewCustomerSheet = true }
                    )
                } else {
                    // Step 2: Amount Entry
                    AmountEntryStep(
                        customer = customer,
                        entryAmount = entryAmount,
                        noteText = noteText,
                        isLoading = isLoading,
                        onNoteChange = { noteText = it },
                        onClearCustomer = viewModel::clearCustomer,
                        onDigit = viewModel::appendDigit,
                        onBackspace = viewModel::clearLast,
                        onDot = { viewModel.appendDigit(".") },
                        onSubmitUdari = { viewModel.submitUdari(noteText) },
                        onSubmitPayment = { viewModel.submitPayment(noteText) }
                    )
                }
            }
        }
    }

    // New Customer Bottom Sheet
    if (showNewCustomerSheet) {
        NewCustomerBottomSheet(
            onDismiss = { showNewCustomerSheet = false },
            onAdd = { name, phone ->
                scope.launch {
                    viewModel.addNewCustomer(name, phone)
                    showNewCustomerSheet = false
                }
            }
        )
    }
}

@Composable
private fun CustomerSelectionStep(
    customers: List<com.namma.santhe.data.model.Customer>,
    customerDues: Map<Int, Double>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectCustomer: (com.namma.santhe.data.model.Customer) -> Unit,
    onNewCustomer: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // New Customer Button
        TextButton(
            onClick = onNewCustomer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Filled.PersonAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.new_customer),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = { Text(stringResource(R.string.search_customers)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Customer list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(customers, key = { it.id }) { customer ->
                CustomerCard(
                    customer = customer,
                    dueAmount = customerDues[customer.id] ?: 0.0,
                    onClick = { onSelectCustomer(customer) },
                    compact = true
                )
            }
        }
    }
}

@Composable
private fun AmountEntryStep(
    customer: com.namma.santhe.data.model.Customer,
    entryAmount: String,
    noteText: String,
    isLoading: Boolean,
    onNoteChange: (String) -> Unit,
    onClearCustomer: () -> Unit,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onDot: () -> Unit,
    onSubmitUdari: () -> Unit,
    onSubmitPayment: () -> Unit
) {
    val amountValid = entryAmount.toDoubleOrNull()?.let { it > 0 } ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Selected customer chip
        AssistChip(
            onClick = onClearCustomer,
            label = {
                Text(customer.name, fontWeight = FontWeight.SemiBold)
            },
            trailingIcon = {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Clear",
                    modifier = Modifier.size(16.dp)
                )
            },
            shape = RoundedCornerShape(20.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Amount display
        Text(
            text = "₹${entryAmount.ifEmpty { "0" }}",
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        if (!amountValid && entryAmount.isNotEmpty()) {
            Text(
                text = stringResource(R.string.error_empty_amount),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Numeric Keypad
        NumericKeypad(
            onDigit = onDigit,
            onBackspace = onBackspace,
            onDot = onDot
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Note field
        OutlinedTextField(
            value = noteText,
            onValueChange = onNoteChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.what_did_you_sell)) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Action Buttons
        Button(
            onClick = onSubmitUdari,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = amountValid && !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ErrorRed,
                contentColor = TextOnPrimary
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = TextOnPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = stringResource(R.string.add_udari),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onSubmitPayment,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = amountValid && !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = ForestGreen
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                brush = androidx.compose.ui.graphics.SolidColor(ForestGreen)
            )
        ) {
            Text(
                text = stringResource(R.string.record_payment),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewCustomerBottomSheet(
    onDismiss: () -> Unit,
    onAdd: (name: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = stringResource(R.string.add_customer),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text(stringResource(R.string.customer_name)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                isError = nameError,
                supportingText = if (nameError) {
                    { Text(stringResource(R.string.error_empty_name)) }
                } else null
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(stringResource(R.string.phone_number)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                    } else {
                        onAdd(name.trim(), phone.trim())
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = stringResource(R.string.add_customer),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
