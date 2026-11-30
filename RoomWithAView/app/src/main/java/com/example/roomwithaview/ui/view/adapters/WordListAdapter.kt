package com.example.roomwithaview.ui.view.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.roomwithaview.R
import com.example.roomwithaview.domain.Word

// con esto se supone que avisa de que se ha pulsado una palabra
interface OnWordClickListener {
    fun onWordClick(word: Word)
}

class WordListAdapter(private val listener: OnWordClickListener) :
    ListAdapter<Word, WordListAdapter.WordViewHolder>(WordsComparator()) {

    // Crea la vista de cada fila
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        return WordViewHolder.create(parent)
    }

    // esto pinta la palabra y avisa cuando se pulsa su fila
    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val current = getItem(position)
        holder.bind(current.word)
        holder.itemView.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                listener.onWordClick(current)
            }
        })
    }

    class WordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val wordItemView: TextView = itemView.findViewById(R.id.textView)

        // Escribe la palabra en la fila
        fun bind(text: String?) {
            wordItemView.text = text
        }

        companion object {
            // Infla el layout de una fila
            fun create(parent: ViewGroup): WordViewHolder {
                val view: View = LayoutInflater.from(parent.context)
                    .inflate(R.layout.recyclerview_item, parent, false)
                return WordViewHolder(view)
            }
        }
    }

    class WordsComparator : DiffUtil.ItemCallback<Word>() {
        // Comprueba si son el mismo elemento
        override fun areItemsTheSame(oldItem: Word, newItem: Word): Boolean {
            return oldItem === newItem
        }

        // Comprueba si tienen el mismo contenido
        override fun areContentsTheSame(oldItem: Word, newItem: Word): Boolean {
            return oldItem.word == newItem.word
        }
    }
}