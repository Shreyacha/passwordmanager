package com.example.passwordmanager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.passwordmanager.SheetType.*
import com.example.passwordmanager.ui.screens.*
import com.example.passwordmanager.viewmodel.PasswordViewModel
import com.example.passwordmanager.viewmodel.PasswordViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppRoot() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot() {

    val context = LocalContext.current
    val vm: PasswordViewModel =
        viewModel(factory = PasswordViewModelFactory(context.applicationContext as android.app.Application))

    val sheetState = rememberModalBottomSheetState()
    var currentSheet by remember { mutableStateOf<SheetType?>(null) }
    var editId by remember { mutableStateOf<Long?>(null) }

    val scope = rememberCoroutineScope()

    // ---------- Modal Sheet Wrapper ----------
    if (currentSheet != null) {
        ModalBottomSheet(
            onDismissRequest = { currentSheet = null },
            sheetState = sheetState
        ) {
            when (val s = currentSheet) {

                // ---------- Add / Edit Sheet ----------
                is SheetType.AddEdit -> {
                    AddEditSheet(
                        title = s.title,
                        initialAccount = s.initialAccount,
                        initialUser = s.initialUser,
                        initialPassword = s.initialPassword,
                        onSave = { acc, user, pwd ->
                            if (s.isEdit && editId != null) {
                                vm.updatePassword(editId!!, acc, user, pwd) {
                                    scope.launch { sheetState.hide() }
                                    currentSheet = null
                                }
                            } else {
                                vm.addPassword(acc, user, pwd, null) {
                                    scope.launch { sheetState.hide() }
                                    currentSheet = null
                                }
                            }
                        },
                        onCancel = {
                            scope.launch { sheetState.hide() }
                            currentSheet = null
                        }
                    )
                }

                // ---------- Details Sheet ----------
                is SheetType.Details -> {
                    DetailsSheet(
                        account = s.account,
                        username = s.username,
                        encryptedPassword = s.encryptedPassword,
                        onShowPassword = { enc -> vm.decryptPassword(enc) },
                        onEdit = {
                            editId = s.id
                            currentSheet = AddEdit(
                                title = "Edit Password",
                                initialAccount = s.account,
                                initialUser = s.username,
                                isEdit = true
                            )
                        },
                        onDelete = {
                            vm.deletePassword(s.id) {
                                scope.launch { sheetState.hide() }
                                currentSheet = null
                            }
                        }
                    )
                }

                null -> TODO()
            }
        }
    }

    // ---------- Home Screen ----------
    HomeScreen(
        vm = vm,
        onAddClicked = {
            currentSheet = SheetType.AddEdit()
            scope.launch { sheetState.show() }
        },
        onShowDetails = { item ->
            currentSheet = SheetType.Details(
                id = item.id,
                account = item.accountType,
                username = item.username,
                encryptedPassword = item.encryptedPassword
            )
            scope.launch { sheetState.show() }
        }
    )
}

sealed class SheetType {
    data class AddEdit(
        val title: String = "Add New Account",
        val initialAccount: String = "",
        val initialUser: String = "",
        val initialPassword: String = "",
        val isEdit: Boolean = false
    ) : SheetType()

    data class Details(
        val id: Long,
        val account: String,
        val username: String,
        val encryptedPassword: String
    ) : SheetType()
}
