package com.example.project_emerguard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView.OnItemClickListener
import androidx.fragment.app.Fragment
import com.example.project_emerguard.databinding.ActivitySafetyFragmentBinding

class SafetyActivityFragment : Fragment() {

    private lateinit var binding: ActivitySafetyFragmentBinding
    private lateinit var safetyGuideAdapter: SafetyGuideAdapter
    private lateinit var safetyGuide: SafetyGuide
    var dataArrayList = ArrayList<SafetyGuide?>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = ActivitySafetyFragmentBinding.inflate(inflater, container, false)

        val imageList = intArrayOf(
            R.drawable.earthquake,
            R.drawable.choking,
            R.drawable.house_fire,
            R.drawable.banjir,
            R.drawable.topan,
            R.drawable.terorist,
            R.drawable.volcano,
            R.drawable.tsunami
        )
        val descList = intArrayOf(
            R.string.Gempa,
            R.string.chokingHazard,
            R.string.Kebakaran,
            R.string.Banjir,
            R.string.Topan,
            R.string.Terorisme,
            R.string.Gunung_Meletus,
            R.string.Tsunami
        )
        val nameList = arrayOf("Gempa", "Tersedak", "Kebakaran", "Banjir", "Angin Topan", "Terorisme", "Gunung Meletus", "Tsunami")

        for (i in imageList.indices) {
            safetyGuide = SafetyGuide(
                nameList[i],
                descList[i], imageList[i]
            )
            dataArrayList.add(safetyGuide)
        }

        safetyGuideAdapter = SafetyGuideAdapter(requireContext(), dataArrayList)
        binding.listview.adapter = safetyGuideAdapter
        binding.listview.isClickable = true

        binding.listview.onItemClickListener = OnItemClickListener { adapterView, view, i, l ->
            val intent = Intent(requireContext(), DetailedSafetyActivity::class.java)
            intent.putExtra("name", nameList[i])
            intent.putExtra("description", descList[i])
            intent.putExtra("image", imageList[i])
            startActivity(intent)
        }

        return binding.root
    }
}
