package com.roybarber.hishob

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
 private val auth by lazy { FirebaseAuth.getInstance() }
 private val db by lazy { FirebaseFirestore.getInstance() }
 private lateinit var page: LinearLayout
 private var date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
 private var worker = "मालक"
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); login() }
 private fun base(title: String) { page=LinearLayout(this).apply { orientation=1; setPadding(24,20,24,20) }; setContentView(ScrollView(this).apply { addView(page) }); page.addView(TextView(this).apply { text=title; textSize=25f; gravity=Gravity.CENTER; setPadding(0,8,0,20) }) }
 private fun field(h: String, pass: Boolean=false)=EditText(this).apply { hint=h; if(pass) inputType=129; page.addView(this,LinearLayout.LayoutParams(-1,-2)) }
 private fun btn(t: String, f:()->Unit) { page.addView(Button(this).apply { text=t; setOnClickListener { f() } },LinearLayout.LayoutParams(-1,-2)) }
 private fun msg(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
 private fun login() { base("ROY BARBER\nहिशोब ॲप"); val e=field("ई-मेल"); val p=field("पासवर्ड",true); btn("लॉगिन") { if(e.text.isBlank()||p.text.isBlank()){msg("ई-मेल आणि पासवर्ड भरा");return@btn}; auth.signInWithEmailAndPassword(e.text.toString().trim(),p.text.toString()).addOnSuccessListener { db.collection("users").document(auth.currentUser!!.uid).get().addOnSuccessListener { worker=it.getString("name")?:e.text.toString(); ledger() } }.addOnFailureListener { msg("लॉगिन झाले नाही. तपशील तपासा") } } }
 private fun ledger() { base("ROY BARBER — हिशोब"); page.addView(TextView(this).apply { text="लॉगिन: $worker"; textSize=18f }); btn("तारीख: $date") { val c=Calendar.getInstance(); DatePickerDialog(this,{_,y,m,d->date=String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d);ledger()},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show() }; val amount=field("रक्कम (₹)"); val note=field("तपशील / ग्राहकाचे नाव"); val type=Spinner(this); type.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("ग्राहकाकडून जमा","वैयक्तिक पैसे घेतले","दुकानात जमा केले")); page.addView(type); btn("नोंद जतन करा") { val a=amount.text.toString().toDoubleOrNull(); if(a==null||a<=0){msg("योग्य रक्कम भरा");return@btn}; val kinds=listOf("collection","personal","deposit"); val row=hashMapOf<String,Any>("date" to date,"worker" to worker,"uid" to auth.currentUser!!.uid,"amount" to a,"type" to kinds[type.selectedItemPosition],"note" to note.text.toString(),"createdAt" to System.currentTimeMillis()); db.collection("entries").add(row).addOnSuccessListener { msg("नोंद जतन झाली");ledger() }.addOnFailureListener { msg("नोंद जतन झाली नाही") } }; btn("लॉगआउट") { auth.signOut();login() }; report() }
 private fun report() { db.collection("entries").whereEqualTo("date",date).get().addOnSuccessListener { s-> var c=0.0;var p=0.0;var d=0.0; page.addView(TextView(this).apply { text="नोंदी — $date";textSize=19f }); s.documents.forEach { x-> val a=x.getDouble("amount")?:0.0; when(x.getString("type")){"collection"->c+=a;"personal"->p+=a;"deposit"->d+=a}; page.addView(TextView(this).apply { text="${x.getString("worker")}: ₹$a — ${x.getString("note")?:""}";setPadding(0,8,0,8) }) }; page.addView(TextView(this).apply { text="ग्राहक जमा: ₹$c\nवैयक्तिक घेतले: ₹$p\nदुकानात जमा: ₹$d\nबाकी: ₹${c+p-d}";textSize=18f }) } }
}
