package com.example.projeto_crud

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHandler(context : Context) : SQLiteOpenHelper(
    context,
    "bdAgenda",
    null,
    1
){
        override fun onCreate(bd: SQLiteDatabase?){
            bd?.execSQL(
                "CREATE TABLE agenda("+
                "_id        INTEGER PRIMARY KEY AUTOINCREMENT, "+
                "nome       TEXT, " +
                "telefone   TEXT, " +
                "email      TEXT, " +
                "datacadastro TEXT) ")
        }

        override fun onUpgrade(bd: SQLiteDatabase?, oldVersion: Int, newVersion: Int){
            bd?.execSQL("DROP TABLE IF EXISTS agenda")
            onCreate(bd)
        }

        fun incluirAgenda(age : Agenda){
            val bd = this.writableDatabase
            val valores = ContentValues()
            valores.put("nome", age.nome)
            valores.put("telefone", age.telefone)
            valores.put("email", age.email)
            valores.put("datacadastro", age.dataCadastro)
            bd.insert("agenda", null, valores)

            bd.close()
        }
        fun alterarAgenda(age : Agenda){
            val bd = this.writableDatabase
            val valores = ContentValues()
            valores.put("nome", age.nome)
            valores.put("telefone", age.telefone)
            valores.put("email", age.email)
            valores.put("datacadastro", age.dataCadastro)
            bd.update(  "agenda",
                        valores,
                        "_id = ${age.id}",
                        null)
            bd.close()
        }
        fun excluirAgenda(age : Agenda){
            val bd = this.writableDatabase
            bd.delete(  "agenda",
                        "_id = ${age.id}",
                        null
            )
        }

        fun pesquisar(id : Int) : Agenda? {
            val bd = this.readableDatabase
            var resultadoConsulta = bd.query(
                "agenda",
                null,
                "_id = ${id}",
                null,
                null,
                null,
                null,)

            if ( resultadoConsulta.moveToNext()) {
                var age = Agenda(
                    resultadoConsulta.getInt(0),
                    resultadoConsulta.getString(1),
                    resultadoConsulta.getString(2),
                    resultadoConsulta.getString(3),
                    resultadoConsulta.getString(4)
                )
                return age
            }
            else{
                return null
            }

        }

        fun listar(): MutableList<Agenda>{
            val bd = this.readableDatabase
            val resultadoConsulta = bd.query("agenda",
                null,
                null,
                null,
                null,
                null,
                null,
                null
                )
            val listaAgenda = mutableListOf<Agenda>()

            while (resultadoConsulta.moveToNext()){
                val age = Agenda(
                    resultadoConsulta.getInt(0),
                    resultadoConsulta.getString(1),
                    resultadoConsulta.getString(2),
                    resultadoConsulta.getString(3),
                    resultadoConsulta.getString(4)
                )
                listaAgenda.add(age)
            }
            return listaAgenda
        }
}

