package com.example.assignment01.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.assignment01.R
import com.example.assignment01.model.Score
import com.example.assignment01.utilities.Constants
import com.example.assignment01.utilities.ScoreRepository
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {

    // null until the map is ready:
    private var googleMap: GoogleMap? = null

    // a place that was requested before the map was ready:
    private var pendingTarget: LatLng? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_map, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val supportMapFragment =
            childFragmentManager.findFragmentById(R.id.map_FRAGMENT) as SupportMapFragment
        // first time -> start at the best score that has a location.
        // after a rotation the map restores its own camera:
        if (savedInstanceState == null)
            pendingTarget = ScoreRepository(requireContext()).getAll()
                .find { it.hasLocation }
                ?.let { LatLng(it.lat!!, it.lng!!) }

        supportMapFragment.getMapAsync(this) // the map arrives later, in onMapReady
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true
        showScores(map, ScoreRepository(requireContext()).getAll())
        pendingTarget?.let { zoom(it.latitude, it.longitude) }
        pendingTarget = null
    }

    private fun showScores(map: GoogleMap, scores: List<Score>) {
        for (score in scores) {
            // a score without a location has no marker:
            val lat = score.lat ?: continue
            val lng = score.lng ?: continue
            map.addMarker(
                MarkerOptions()
                    .position(LatLng(lat, lng))
                    .title("${score.name} · ${score.score}")
            )
        }
    }

    fun zoom(lat: Double, lng: Double) {
        val target = LatLng(lat, lng)
        val map = googleMap
        if (map == null) {
            pendingTarget = target
            return
        }
        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(target, Constants.HighScores.MAP_ZOOM)
        )
    }
}
