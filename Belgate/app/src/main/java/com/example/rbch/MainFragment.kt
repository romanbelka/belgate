package com.example.rbch

import android.annotation.SuppressLint
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isGone
import com.example.rbch.databinding.FragmentMainBinding
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*
import java.text.SimpleDateFormat
import java.util.*


class MainFragment : Fragment(R.layout.fragment_main) {
    companion object {
        const val TAG = "MqttAndroidClient"
    }

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!
    private lateinit var mqttClient: MqttAndroidClient
    var nd = 0
    var timer = 1
    var time1 = "00:00"
    var time2 = "00:00"

    @SuppressLint("ResourceAsColor")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMainBinding.bind(view)

        connect(requireContext())

        fun basicAlert() {
            val builder = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog2)
            builder.setIcon(R.drawable.ikonarb)
            builder.setTitle("Night/Day mode")
            builder.setNegativeButton("NO") { dialog, _ ->
                dialog.dismiss()
            }
            if (nd == 1) {
                builder.setMessage("Turn off N/D mode?")
                builder.setPositiveButton("YES") { _, _ ->
                    publish("doors", "NDoff")
                    binding.nddis.setImageResource(R.drawable.nddis)
                    binding.timerikona.setImageResource(R.drawable.timericon)
                    nd = 0
                }
            } else if (nd == 0) {
                builder.setMessage("Turn on N/D mode?")
                builder.setPositiveButton("YES") { _, _ ->
                    publish("doors", "NDon")
                    binding.nddis.setImageResource(R.drawable.ndcon)
                    binding.timerikona.setImageResource(R.drawable.timerdisabled)
                    nd = 1
                }
            }
            builder.show()
        }

        binding.nddis.setOnClickListener {
            if (timer == 1)
                basicAlert()
            else if (timer == 0) {
                Toast.makeText(requireContext(), "Timer is ON ", Toast.LENGTH_SHORT).show()
            }
        }

        binding.button.setOnClickListener {
            if (nd == 0 && timer == 1) {
                publish("doors", "triggerMQTT")
            } else if (nd == 1) {
                Toast.makeText(requireContext(), "Night/Day mode is ON ", Toast.LENGTH_SHORT).show()
            } else if (timer == 0) {
                Toast.makeText(requireContext(), "Timer is ON ", Toast.LENGTH_SHORT).show()
            }
        }
        binding.timerikona.setOnClickListener {
            if (nd == 1) {
                Toast.makeText(requireContext(), "Night/Day mode is ON ", Toast.LENGTH_SHORT).show()
            } else if (nd == 0) {
                val builder2 = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
                    .create()
                val view = layoutInflater.inflate(R.layout.timer_dialog, null)
                val timeDown = view.findViewById<TextView>(R.id.textDOWN)
                val timeUp = view.findViewById<TextView>(R.id.textUP)
                timeUp.setText(time1)
                timeDown.setText(time2)
                if (timer == 1)
                    view.findViewById<Button>(R.id.buttonTOn).setText("TURN ON")
                else if (timer == 0)
                    view.findViewById<Button>(R.id.buttonTOn).setText("TURN OFF")
                view.findViewById<ImageView>(R.id.timerichup)
                    .setOnClickListener {
                        val cal = Calendar.getInstance()
                        val timeSetListener =
                            TimePickerDialog.OnTimeSetListener { timePicker, hour, minute ->
                                cal.set(Calendar.HOUR_OF_DAY, hour)
                                cal.set(Calendar.MINUTE, minute)
                                timeUp.setText(SimpleDateFormat("HH:mm").format(cal.time))
                                time1 = timeUp.text as String
                            }
                        TimePickerDialog(
                            requireContext(),
                            timeSetListener,
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            true
                        ).show()
                    }

                view.findViewById<ImageView>(R.id.timerichdown)
                    .setOnClickListener {
                        val cal = Calendar.getInstance()
                        val timeSetListener =
                            TimePickerDialog.OnTimeSetListener { timePicker, hour, minute ->
                                cal.set(Calendar.HOUR_OF_DAY, hour)
                                cal.set(Calendar.MINUTE, minute)
                                timeDown.setText(SimpleDateFormat("HH:mm").format(cal.time))
                                time2 = timeDown.text as String
                            }
                        TimePickerDialog(
                            requireContext(),
                            timeSetListener,
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            true
                        ).show()
                    }

                view.findViewById<Button>(R.id.buttonTOn).setOnClickListener {
                    if (timer == 1) {
                        view.findViewById<Button>(R.id.buttonTOn).setText("TURN OFF")
                        binding.timerikona.setImageResource(R.drawable.timericonred)
                        binding.nddis.setImageResource(R.drawable.nddisabled)
                        publish("doors", "timeron;" + time1 + ";" + time2)
                        timer = 0
                    } else if (timer == 0) {
                        view.findViewById<Button>(R.id.buttonTOn).setText("TURN ON")
                        binding.timerikona.setImageResource(R.drawable.timericon)
                        if (nd == 1)
                            binding.nddis.setImageResource(R.drawable.ndcon)
                        else if (nd == 0)
                            binding.nddis.setImageResource(R.drawable.nddis)
                        publish("doors", "timeroff")
                        timer = 1
                    }
                }
                view.findViewById<Button>(R.id.buttonCancel).setOnClickListener {
                    builder2.cancel()
                }

                builder2.setView(view)
                builder2.setCanceledOnTouchOutside(false)
                builder2.show()
            }
        }
    }


    private fun connect(context: Context) {
        mqttClient = MqttAndroidClient(context, Config.SERVER_URI, Config.CLIENT_ID)
        mqttClient.setCallback(object : MqttCallback {
            @SuppressLint("SetTextI18n")
            override fun messageArrived(topic: String?, message: MqttMessage?) {
                val sprava = message.toString()
                val aktual = sprava.split(" ")
                val tema = topic
                Log.d(TAG, "Receive message: ${message.toString()} from topic: $topic ")

                if (sprava == "WIFI1" && tema == "doors")
                    binding.wifidisIcon.setImageResource(R.drawable.wificon_icon)
                else if (sprava == "WIFI0")
                    binding.wifidisIcon.setImageResource(R.drawable.wifidis_icon)

                if (sprava == "GATEOPENED" && tema == "doors") {
                    binding.motionLayout.jumpToState(R.id.end)
                    binding.elcon.setImageResource(R.drawable.arrowupg)
                    binding.buttonText.text = "CLOSE"
                    binding.progressBar.isGone = true
                    Toast.makeText(requireContext(), "Gate is OPENED ", Toast.LENGTH_SHORT).show()
                } else if (sprava == "GATECLOSED" && tema == "doors") {
                    binding.motionLayout.jumpToState(R.id.start)
                    binding.elcon.setImageResource(R.drawable.arrowdowng)
                    binding.buttonText.text = "OPEN"
                    binding.progressBar.isGone = true
                    Toast.makeText(requireContext(), "Gate is CLOSED ", Toast.LENGTH_SHORT).show()
                }

                if (sprava == "GATESTOPPED" && tema == "doors") {
                    binding.elcon.setImageResource(R.drawable.errorg)
                } else if (sprava == "OPENING" && tema == "doors") {
                    binding.elcon.setImageResource(R.drawable.arrowupno)
                } else if (sprava == "CLOSING" && tema == "doors") {
                    binding.elcon.setImageResource(R.drawable.arrowdowno)
                } else if (sprava == "GATEERROR" && tema == "doors") {
                    binding.elcon.setImageResource(R.drawable.error)
                }
                if (sprava == "NDON" && tema == "doors") {
                    nd = 1
                    binding.nddis.setImageResource(R.drawable.ndcon)
                    binding.timerikona.setImageResource(R.drawable.timerdisabled)
                } else if (sprava == "NDOFF" && tema == "doors") {
                    nd = 0
                }
                if (tema == "doors/APP") {
                    time1 = aktual[0]
                    time2 = aktual[1]
                    if (aktual[2] == "1") {
                        timer = 0
                        binding.timerikona.setImageResource(R.drawable.timericonred)
                        binding.nddis.setImageResource(R.drawable.nddisabled)
                    }
                }
            }

            override fun connectionLost(cause: Throwable?) {
                Log.d(TAG, "Connection lost ${cause.toString()}")
            }

            override fun deliveryComplete(token: IMqttDeliveryToken?) {

            }
        })
        val options = MqttConnectOptions()
        options.userName = Config.USERNAME
        options.password = Config.PASSWORD.toCharArray()
        try {
            mqttClient.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "Connection success")
                    subscribe("doors")
                    subscribe("doors/app")
                    publish("doors", "WIFICHECK")
                    publish("doors", "GATECHECK")
                    publish("doors", "NDCHECK")
                    publish("doors", "TIMECHECK")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Connection failure")
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }

    }

    fun subscribe(topic: String, qos: Int = 0) {
        try {
            mqttClient.subscribe(topic, qos, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "Subscribed to $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Failed to subscribe $topic")
                }
            }).actionCallback
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    private fun unsubscribe(topic: String) {
        try {
            mqttClient.unsubscribe(topic, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "Unsubscribed to $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Failed to unsubscribe $topic")
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    private fun publish(topic: String, msg: String, qos: Int = 1, retained: Boolean = false) {
        try {
            val message = MqttMessage()
            message.payload = msg.toByteArray()
            message.qos = qos
            message.isRetained = retained
            mqttClient.publish(topic, message, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "$msg published to $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Failed to publish $msg to $topic")
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    private fun disconnect() {
        try {
            mqttClient.disconnect(null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "Disconnected")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Failed to disconnect")
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unsubscribe("doors")
        unsubscribe("doors/app")
        disconnect()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}