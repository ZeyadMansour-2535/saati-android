package com.zeyad.saati.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeyad.saati.AppState
import com.zeyad.saati.L
import com.zeyad.saati.LocalPal
import com.zeyad.saati.PendingTask
import com.zeyad.saati.TaskItem
import com.zeyad.saati.cnt
import com.zeyad.saati.monthPrefix
import com.zeyad.saati.shortDate

@Composable
fun TasksScreen(app: AppState) {
    val tasks = app.payload?.tasks ?: emptyList()
    val q = app.queue
    val total = tasks.size + q.size

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            AppBar(title = L("المهام", "Tasks"), onBack = { app.screen = "main" }, actions = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Pill(if (total > 0) cnt(total, "مهمة", "task", "tasks") else L("فاضي", "Empty"))
                    Pill(L("المنجزة", "Done")) { app.screen = "done" }
                }
            })
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (item in q) PendingRow(item)
                for (t in tasks) TaskRow(app, t)
                if (total == 0) {
                    EmptyBox(L("مفيش مهام لسه.\nاضغط «مهمة جديدة» تحت.", "No tasks yet.\nTap «New task» below."))
                }
                Spacer(Modifier.height(84.dp))
                Hair()
                NoteText(
                    L(
                        "المهمة بتتكتب في ورقة «مهامي» في نفس الشيت.",
                        "The task is written to the «مهامي» sheet in the same spreadsheet."
                    ),
                    align = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
            PrimaryButton(L("مهمة جديدة", "New task"), Modifier.fillMaxWidth()) { app.sheet = "task" }
        }
    }
}

@Composable
private fun TaskRow(app: AppState, t: TaskItem) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .then(
                    if (t.done) {
                        Modifier.background(Brush.verticalGradient(listOf(pal.a1, pal.a2)))
                    } else {
                        Modifier.border(2.dp, pal.line2, CircleShape)
                    }
                )
                .clickable { app.tickTask(t) },
            contentAlignment = Alignment.Center
        ) {
            if (t.done) CheckIcon(pal.btnInk)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                t.task,
                color = if (t.done) pal.ink3 else pal.ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 24.sp,
                textDecoration = if (t.done) TextDecoration.LineThrough else null
            )
            Spacer(Modifier.height(3.dp))
            Text(meta(t), color = pal.ink3, fontSize = 12.5.sp)
        }
    }
}

private fun meta(t: TaskItem): String {
    var s = if (t.today) L("النهارده", "Today") else t.date
    if (t.time.isNotBlank()) s = s + " · " + t.time
    if (t.done && t.doneDate.isNotBlank()) s = s + L(" · خلصت ", " · done ") + shortDate(t.doneDate)
    return s
}

@Composable
private fun PendingRow(item: PendingTask) {
    val pal = LocalPal.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(pal.card)
            .border(1.dp, pal.hair, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(Modifier.size(26.dp).clip(CircleShape).border(2.dp, pal.line2, CircleShape))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.task, color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(
                item.date + (if (item.time.isNotBlank()) " · " + item.time else ""),
                color = pal.ink3,
                fontSize = 12.5.sp
            )
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, pal.hair, RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 2.dp)
            ) {
                Text(L("لسه بتتسجل…", "Saving…"), color = pal.ink2, fontSize = 11.5.sp)
            }
        }
    }
}

@Composable
fun DoneScreen(app: AppState) {
    val pal = LocalPal.current
    val p = app.payload
    val pre = monthPrefix(p)
    val list = (p?.tasks ?: emptyList())
        .filter { it.done && it.doneDate.isNotBlank() && it.doneDate.startsWith(pre) }
        .sortedByDescending { it.doneDate }

    Column(Modifier.fillMaxSize()) {
        AppBar(title = L("المهام المنجزة", "Done tasks"), onBack = { app.screen = "tasks" }, actions = {
            Pill(if (list.isEmpty()) L("فاضي", "Empty") else cnt(list.size, "مهمة", "task", "tasks"))
        })
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (list.isEmpty()) {
                EmptyBox(
                    L(
                        "مفيش مهام خلصتها الشهر ده لسه.\nعلّم على أي مهمة في شاشة المهام.",
                        "No tasks finished this month yet.\nTick a task on the Tasks screen."
                    )
                )
            }
            for (t in list) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(pal.card)
                        .border(1.dp, pal.hair, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(shortDate(t.doneDate), color = pal.ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(12.dp))
                    Text(t.task, color = pal.ink2, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    CheckIcon(pal.a1, 16.dp)
                }
            }
        }
    }
}
