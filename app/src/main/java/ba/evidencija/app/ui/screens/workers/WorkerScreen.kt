package ba.evidencija.app.ui.screens.workers


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ba.evidencija.app.data.local.entity.WorkerEntity
import ba.evidencija.app.ui.viewmodel.WorkerViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.ui.text.font.FontWeight

@Composable
fun WorkersScreen(

    viewModel: WorkerViewModel = hiltViewModel()

){


    val workers by viewModel.workers.collectAsState()


    var showDialog by remember {
        mutableStateOf(false)
    }

    var selectedWorkerId by remember {
        mutableStateOf<Long?>(null)
    }

    var selectedWorker = workers.find {
        it.id == selectedWorkerId
    }

    Scaffold(


        floatingActionButton = {


            FloatingActionButton(

                onClick = {

                    selectedWorker = null

                    showDialog = true

                },
                containerColor = MaterialTheme.colorScheme.primary,

                contentColor = MaterialTheme.colorScheme.onPrimary

            ){

                Text("+")
            }


        }


    ) { padding ->


        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)

        ) {


            Text(

                text = "Radnici",

                style = MaterialTheme.typography.headlineSmall,

                fontWeight = FontWeight.Bold,

            )



            Spacer(
                modifier = Modifier.height(16.dp)
            )


            if (workers.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Trenutno nema radnika.\nDodajte ih klikom na dugme \"+\".",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(32.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                LazyColumn {


                    items(workers) { worker ->


                        SwipeableWorkerItem(

                            worker = worker,


                            onActivityChange = { active ->


                                viewModel.setWorkerActivity(

                                    worker.id,

                                    active

                                )

                            },


                            onDelete = {


                                viewModel.deleteWorker(

                                    worker.id

                                )


                            },


                            onEdit = {

                                selectedWorkerId = worker.id

                                showDialog = true

                            }


                        )


                    }


                }


            }


        }
    }


    if(showDialog){

        AddWorkerDialog(

            worker = selectedWorker,

            onDismiss = {

                showDialog = false
                selectedWorkerId = null

            },

            onSave = { worker ->

                if(worker.id == 0L){

                    viewModel.addWorker(worker)

                }
                else{

                    viewModel.updateWorker(worker)

                }

                showDialog = false
                selectedWorkerId = null

            }

        )

    }


}






@Composable
fun WorkerItem(

    worker: WorkerEntity,

    onActivityChange:(Boolean)->Unit

){


    Card(

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface

        ),

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)

    ){


        Row(

            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically,

        ){

            val contentAlpha =
                if(worker.isActive) 1f else 0.45f

            Column(
                modifier = Modifier.alpha(contentAlpha)
            ) {

                Text(

                    text =
                        "${worker.firstName} ${worker.lastName}",

                    style =
                        MaterialTheme.typography.titleMedium

                )


                worker.hourRate?.let { rate ->

                    if(rate > 0){

                        Text(
                            text = "Satnica: ${rate}€"
                        )

                    }

                }



                Text(

                    text =
                        if(worker.isActive)
                            "Aktivan"
                        else
                            "Neaktivan"

                )


            }



            Switch(

                checked = worker.isActive,

                onCheckedChange = onActivityChange,


                colors = SwitchDefaults.colors(

//                    checkedThumbColor =
//                        MaterialTheme.colorScheme.primary,
//
//                    checkedTrackColor =
//                        MaterialTheme.colorScheme.secondary,

                    uncheckedThumbColor =
                        MaterialTheme.colorScheme.primary,

                    uncheckedTrackColor =
                        MaterialTheme.colorScheme.surface

                )

            )


        }


    }


}







@Composable
fun AddWorkerDialog(

    worker: WorkerEntity?,

    onDismiss:()->Unit,

    onSave:(WorkerEntity)->Unit

){


    var errorMessage by remember {
        mutableStateOf("")
    }


    var firstName by remember {
        mutableStateOf("")
    }


    var lastName by remember {
        mutableStateOf("")
    }


    var rate by remember {
        mutableStateOf("")
    }



    LaunchedEffect(worker?.id) {


        firstName = worker?.firstName ?: ""

        lastName = worker?.lastName ?: ""

        rate = worker?.hourRate?.toString() ?: ""


    }




    AlertDialog(

        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,


        title = {

            Text(

                if(worker == null)
                    "Novi radnik"
                else
                    "Uredi radnika"

            )

        },



        text = {

            Column {


                OutlinedTextField(

                    value = firstName,

                    onValueChange = {
                        firstName = it
                    },

                    label = {
                        Text("Ime")
                    }

                )


                Spacer(
                    Modifier.height(8.dp)
                )


                OutlinedTextField(

                    value = lastName,

                    onValueChange = {
                        lastName = it
                    },

                    label = {
                        Text("Prezime")
                    }

                )


                Spacer(
                    Modifier.height(8.dp)
                )


                OutlinedTextField(

                    value = rate,

                    onValueChange = {

                        if(it.matches(Regex("^\\d*\\.?\\d*$"))) {

                            rate = it

                        }

                    },

                    label = {
                        Text("Satnica")
                    }

                )


            }

        },


        confirmButton = {


            Button(

                onClick = {


                    if(
                        firstName.isBlank()
                        ||
                        lastName.isBlank()
                    ){

                        errorMessage = "Ime i prezime su obavezni"

                        return@Button

                    }



                    val newWorker = WorkerEntity(

                        id = worker?.id ?: 0,

                        firstName = firstName.trim(),

                        lastName = lastName.trim(),

                        hourRate = rate.toDoubleOrNull(),

                        isActive = worker?.isActive ?: true,

                        isDeleted = worker?.isDeleted ?: false,

                        createdAt = worker?.createdAt ?: System.currentTimeMillis()

                    )


                    onSave(newWorker)


                }

            ){

                Text("Sačuvaj")

            }


        },


        dismissButton = {

            TextButton(

                onClick = onDismiss

            ){

                Text("Otkaži")

            }

        }

    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableWorkerItem(

    worker: WorkerEntity,

    onActivityChange:(Boolean)->Unit,

    onDelete:()->Unit,

    onEdit:()->Unit

){

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }



    val dismissState = rememberSwipeToDismissBoxState(

        confirmValueChange = { value ->


            when(value){


                SwipeToDismissBoxValue.EndToStart -> {

                    showDeleteDialog = true

                    false

                }



                SwipeToDismissBoxValue.StartToEnd -> {


                    onEdit()

                    false

                }



                else -> false

            }

        }

    )



    SwipeToDismissBox(


        state = dismissState,


        backgroundContent = {


            val direction =
                dismissState.dismissDirection



            if(direction ==
                SwipeToDismissBoxValue.EndToStart){


                Box(

                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),

                    contentAlignment =
                        Alignment.CenterEnd

                ){

                    Text(
                        text = "Obriši"
                    )

                }


            }
            else if(direction ==
                SwipeToDismissBoxValue.StartToEnd){


                Box(

                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),

                    contentAlignment =
                        Alignment.CenterStart

                ){

                    Text(
                        text = "Uredi"
                    )

                }

            }


        }


    ){


        WorkerItem(

            worker = worker,

            onActivityChange = onActivityChange

        )


    }



    if(showDeleteDialog){


        AlertDialog(
            containerColor = MaterialTheme.colorScheme.surface,
            onDismissRequest = {

                showDeleteDialog = false

            },


            title = {

                Text(
                    "Brisanje radnika"
                )

            },


            text = {

                Text(
                    "Da li ste sigurni da želite obrisati radnika?"
                )

            },


            confirmButton = {

                Button(

                    onClick = {


                        onDelete()


                        showDeleteDialog=false


                    }

                ){

                    Text("Obriši")

                }


            },


            dismissButton = {


                TextButton(

                    onClick = {

                        showDeleteDialog=false

                    }

                ){

                    Text("Otkaži")

                }

            }


        )


    }


}