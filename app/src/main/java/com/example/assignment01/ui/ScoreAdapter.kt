package com.example.assignment01.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.assignment01.R
import com.example.assignment01.model.Score
import com.google.android.material.textview.MaterialTextView

class ScoreAdapter(
    private val scores: List<Score>,
    private val onClick: (Score) -> Unit
) : RecyclerView.Adapter<ScoreAdapter.ScoreViewHolder>() {

    // holds the views of one row, so they are found only once:
    class ScoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val score_LBL_rank: MaterialTextView = itemView.findViewById(R.id.score_LBL_rank)
        val score_LBL_name: MaterialTextView = itemView.findViewById(R.id.score_LBL_name)
        val score_LBL_score: MaterialTextView = itemView.findViewById(R.id.score_LBL_score)
        val score_IMG_location: AppCompatImageView = itemView.findViewById(R.id.score_IMG_location)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_score, parent, false)
        return ScoreViewHolder(view)
    }

    override fun getItemCount(): Int = scores.size

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        val score = scores[position]
        holder.score_LBL_rank.text = (position + 1).toString()
        holder.score_LBL_name.text = score.name
        holder.score_LBL_score.text = score.score.toString()
        // rows are recycled, so both cases must be set:
        holder.score_IMG_location.visibility =
            if (score.hasLocation) View.VISIBLE else View.INVISIBLE
        holder.itemView.setOnClickListener { onClick(score) }
    }
}
