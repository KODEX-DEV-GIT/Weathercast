@file:Suppress("MISSING_DEPENDENCY_SUPERCLASS_WARNING")

package com.tac.weathercast.tasks

import com.tac.weathercast.utils.LoadingDialog
import android.content.Context
import android.text.TextUtils
import android.util.Log
import androidx.preference.PreferenceManager
import com.google.android.material.snackbar.Snackbar
import com.tac.weathercast.Constants
import com.tac.weathercast.R
import com.tac.weathercast.activities.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.Closeable
import java.io.IOException
import java.io.InputStreamReader
import java.io.UnsupportedEncodingException
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

abstract class GenericRequestTask(
    protected var context: Context,
    protected var activity: MainActivity,
    protected var progressDialog: LoadingDialog,
) {
    open var loading: Int = 0
    private var job: Job? = null

    protected open fun onPreExecute() {
        incLoadingCounter()
        if (!progressDialog.isShowing) {
            progressDialog.setMessage(context.getString(R.string.downloading_data))
            progressDialog.setCanceledOnTouchOutside(false)
            progressDialog.show()
        }
    }

    protected open fun doInBackground(vararg params: String): TaskOutput {
        val output = TaskOutput()

        var response = ""
        var reqParams = arrayOf<String>()

        if (params.isNotEmpty()) {
            val zeroParam = params[0]
            if ("cachedResponse" == zeroParam) {
                response = params[1]
                output.taskResult = TaskResult.SUCCESS
            } else if ("coords" == zeroParam) {
                val lat = params[1]
                val lon = params[2]
                reqParams = arrayOf("coords", lat, lon)
            } else if ("city" == zeroParam) {
                reqParams = arrayOf("city", params[1])
            }
        }

        if (response.isEmpty()) {
            try {
                val url = provideURL(reqParams)
                Log.i("URL", url.toString())
                val urlConnection = url.openConnection() as HttpURLConnection
                if (urlConnection.responseCode == 200) {
                    val inputStreamReader = InputStreamReader(urlConnection.inputStream)
                    val r = BufferedReader(inputStreamReader)

                    val stringBuilder = java.lang.StringBuilder()
                    var line: String?
                    while (r.readLine().also { line = it } != null) {
                        stringBuilder.append(line)
                        stringBuilder.append("\n")
                    }
                    response += stringBuilder.toString()
                    close(r)
                    urlConnection.disconnect()
                    Log.i("Task", "done successfully")
                    output.taskResult = TaskResult.SUCCESS
                    MainActivity.saveLastUpdateTime(
                        PreferenceManager.getDefaultSharedPreferences(
                            context
                        )
                    )
                } else if (urlConnection.responseCode == 429) {
                    Log.i("Task", "too many requests")
                    output.taskResult = TaskResult.TOO_MANY_REQUESTS
                } else {
                    Log.i("Task", "bad response " + urlConnection.responseCode)
                    output.taskResult = TaskResult.BAD_RESPONSE
                }
            } catch (e: IOException) {
                Log.e("IOException Data", response)
                e.printStackTrace()
                output.taskResult = TaskResult.IO_EXCEPTION
            }
        }

        if (TaskResult.SUCCESS == output.taskResult) {
            val parseResult = parseResponse(response)
            if (ParseResult.CITY_NOT_FOUND == parseResult) {
                restorePreviousCity()
            }
            output.parseResult = parseResult
        }

        return output
    }

    protected open fun onPostExecute(output: TaskOutput) {
        if (activity.isFinishing || activity.isDestroyed) {
            return
        }
        if (loading == 1) {
            progressDialog.dismiss()
        }
        decLoadingCounter()
        updateMainUI()
        handleTaskOutput(output)
    }

    fun execute(vararg params: String) {
        onPreExecute()
        job = CoroutineScope(Dispatchers.Main).launch {
            val result = withContext(Dispatchers.IO) {
                doInBackground(*params)
            }
            onPostExecute(result)
        }
    }

    fun cancel() {
        job?.cancel()
    }

    protected fun handleTaskOutput(output: TaskOutput) {
        when (output.taskResult) {
            TaskResult.SUCCESS -> {
                val parseResult = output.parseResult
                if (ParseResult.CITY_NOT_FOUND == parseResult) {
                    Snackbar.make(
                        activity.findViewById(android.R.id.content),
                        context.getString(R.string.msg_city_not_found),
                        Snackbar.LENGTH_LONG
                    ).show()
                } else if (ParseResult.JSON_EXCEPTION == parseResult) {
                    Snackbar.make(
                        activity.findViewById(android.R.id.content),
                        context.getString(R.string.msg_err_parsing_json),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }

            TaskResult.TOO_MANY_REQUESTS -> {
                Snackbar.make(
                    activity.findViewById(android.R.id.content),
                    context.getString(R.string.msg_too_many_requests),
                    Snackbar.LENGTH_LONG
                ).show()
            }

            TaskResult.BAD_RESPONSE -> {}
            TaskResult.IO_EXCEPTION -> {
                Snackbar.make(
                    activity.findViewById(android.R.id.content),
                    context.getString(R.string.msg_connection_not_available),
                    Snackbar.LENGTH_LONG
                ).show()
            }

            else -> {}
        }
    }

    private fun getLanguage(): String {
        var language = Locale.getDefault().language
        if (language == "cs") {
            language = "cz"
        }
        return language
    }

    @Throws(UnsupportedEncodingException::class, MalformedURLException::class)
    private fun provideURL(reqParams: Array<String>): URL {
        val sp = PreferenceManager.getDefaultSharedPreferences(context)
        val apiKey = sp.getString("apiKey", activity.resources.getString(R.string.apiKey))

        val urlBuilder = java.lang.StringBuilder("https://api.openweathermap.org/data/2.5/")
        urlBuilder.append(getAPIName()).append("?")
        if (reqParams.isNotEmpty()) {
            val zeroParam = reqParams[0]
            if ("coords" == zeroParam) {
                urlBuilder.append("lat=").append(reqParams[1]).append("&lon=").append(reqParams[2])
            } else if ("city" == zeroParam) {
                urlBuilder.append("q=").append(reqParams[1])
            }
        } else {
            val cityId = sp.getString("cityId", Constants.DEFAULT_CITY_ID)
            urlBuilder.append("id=").append(URLEncoder.encode(cityId, "UTF-8"))
        }
        urlBuilder.append("&lang=").append(getLanguage())
        urlBuilder.append("&mode=json")
        urlBuilder.append("&appid=").append(apiKey)

        return URL(urlBuilder.toString())
    }

    private fun restorePreviousCity() {
        if (!TextUtils.isEmpty(activity.recentCityId)) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            editor.putString("cityId", activity.recentCityId)
            editor.commit()
            activity.recentCityId = ""
        }
    }

    private fun close(x: Closeable?) {
        try {
            x?.close()
        } catch (e: IOException) {
            Log.e("IOException Data", "Error occurred while closing stream")
        }
    }

    private fun incLoadingCounter() {
        loading++
    }

    private fun decLoadingCounter() {
        loading--
    }

    protected open fun updateMainUI() {}

    protected abstract fun parseResponse(response: String?): ParseResult

    protected abstract fun getAPIName(): String
}
