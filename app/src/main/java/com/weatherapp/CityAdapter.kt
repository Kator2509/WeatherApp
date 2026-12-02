package com.weatherapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.weatherapp.data.model.CityWeather
import com.weatherapp.util.WeatherCodeMapper
import kotlin.math.roundToInt

class CityAdapter(
    private val items: List<CityWeather>,
    private val onClick: (CityWeather) -> Unit
) : RecyclerView.Adapter<CityAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val cityName: TextView = view.findViewById(R.id.cityName)
        val temperature: TextView = view.findViewById(R.id.cityTemp)
        val description: TextView = view.findViewById(R.id.cityDescription)
        val icon: ImageView = view.findViewById(R.id.cityIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_city, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val current = item.weather.current

        holder.cityName.text = item.city.name
        holder.temperature.text = "${current?.temperature?.roundToInt() ?: "--"}°C"
        holder.description.text = WeatherCodeMapper.getDescription(holder.itemView.context, current?.weatherCode)
        holder.icon.setImageResource(WeatherCodeMapper.getIcon(current?.weatherCode))
        holder.icon.contentDescription = holder.description.text

        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size
}