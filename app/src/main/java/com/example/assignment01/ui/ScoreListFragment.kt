package com.example.assignment01.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.assignment01.R
import com.example.assignment01.interfaces.Callback_ScoreClicked
import com.example.assignment01.utilities.ScoreRepository
import com.google.android.material.textview.MaterialTextView

class ScoreListFragment : Fragment() {

    private lateinit var scoreList_RV_scores: RecyclerView
    private lateinit var scoreList_LBL_empty: MaterialTextView

    var callbackScoreClicked: Callback_ScoreClicked? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v: View = inflater.inflate(R.layout.fragment_score_list, container, false)
        findViews(v)
        initViews()
        return v
    }

    private fun findViews(view: View) {
        scoreList_RV_scores = view.findViewById(R.id.scoreList_RV_scores)
        scoreList_LBL_empty = view.findViewById(R.id.scoreList_LBL_empty)
    }

    private fun initViews() {
        val scores = ScoreRepository(requireContext()).getAll()
        scoreList_LBL_empty.visibility = if (scores.isEmpty()) View.VISIBLE else View.GONE
        scoreList_RV_scores.layoutManager = LinearLayoutManager(requireContext())
        scoreList_RV_scores.adapter = ScoreAdapter(scores) { score ->
            callbackScoreClicked?.scoreClicked(score)
        }
    }
}
