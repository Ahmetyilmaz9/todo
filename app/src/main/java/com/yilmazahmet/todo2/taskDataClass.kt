package com.yilmazahmet.todo2

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class taskDataClass(
    @DocumentId
                         val id: String = "",
    val name: String = "",
    val description: String = "",
    val date: Timestamp = Timestamp.now(),
    val priority: String = "",
    val location: String = "",
    @get:PropertyName("completed") @set:PropertyName("completed")
    var isCompleted: Boolean = false,
    val userId: String = ""
    )
