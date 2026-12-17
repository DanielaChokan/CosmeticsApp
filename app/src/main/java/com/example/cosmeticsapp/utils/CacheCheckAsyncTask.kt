package com.example.cosmeticsapp.utils

import android.os.AsyncTask
import android.util.Log

@Suppress("DEPRECATION")
class CacheCheckAsyncTask(
    private val onCompleted: (String) -> Unit
) : AsyncTask<Int, Void, String>() {

    override fun doInBackground(vararg params: Int?): String {
        val count = params.firstOrNull() ?: 0
        Thread.sleep(200) // Імітація фонової перевірки індексів локального сховища
        Log.d("CacheCheckAsyncTask", "Перевірено записів у локальному кеші: $count")
        return "Локальний каталог актуальний ($count поз.)"
    }

    override fun onPostExecute(result: String) {
        super.onPostExecute(result)
        onCompleted(result)
    }
}