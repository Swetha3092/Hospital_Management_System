package com.hospitalmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class Hospitalmanagement {
	
private static  final String url="jdbc:mysql://localhost:3306/hospitalm";

private static final String username="root";
private static final String password="root";

public static void main(String[] args)
{
	try
	{
		Class.forName("com.mysql.cj.jdbc.Driver");
	}
	catch(Exception e)
	{
		
	}
	
	Scanner scn=new Scanner(System.in);
	try
	{
		Connection connection = DriverManager.getConnection(url,username,password);
		
		System.out.println("Connected db");
		
		Patient patient=new Patient(connection,scn);
		Doctors doctor=new Doctors(connection);
		while(true)
		{
			System.out.println("Welcome to ABC Hospital Management");
			System.out.println("1,Add patient");
			System.out.println("2,View Patient");
			System.out.println("3,View Doctors");
			System.out.println("4,View book Appointment");
			System.out.println("5,Exit");
			
			System.out.println("Enter your Choice");
			int choice=scn.nextInt();
			
			switch(choice)
			{
			case 1:patient.addPatient();
			break;
			case 2:patient.viewpatient();
			break;
			case 3:doctor.viewDoctor();
			break;
			case 4:bookappointment(patient, doctor, connection, scn);
			
			System.out.println();
			break;
			case 5:return;
			
			default:System.out.println("Invalid request");
			break;
			
			}
			
		}
		
	}
	catch(Exception e)
	{
		e.printStackTrace();
	}
}

public static void bookappointment(Patient patient,Doctors doctors,Connection connection,Scanner scn)
{
	System.out.println("Enter the Patient id: ");
	int patientId = scn.nextInt();
	
	System.out.println("Enter the Patient Name: ");
	String patientsname = scn.next();
	
	System.out.println("Enter the Doctor id: ");
	int doctorid = scn.nextInt();
	
	System.out.println("Enter the Appointment Date(YYYY-MM-DD) ");
	String appointmentdate = scn.next();
	
	if(patient.getPatientsId(patientId)&&doctors.getdoctorid(doctorid))
	{
		if(checkdoctoravailablility(doctorid,appointmentdate,connection))
		{
			String appointmentquery="INSERT INTO appointments(patient_id,doctor_id,appointment_date)VALUES(?,?,?)";
			
			try
			{
				PreparedStatement p=connection.prepareStatement(appointmentquery);
				p.setInt(1,  patientId);
				//p.setString(2, patientsname);
				p.setInt(2, doctorid);
				p.setString(3, appointmentdate);
				
				int rowsaffected=p.executeUpdate();
				
				if(rowsaffected>0)
				{
					System.out.println("Appointment Booked");
					
				}
				else
				{
					System.out.println("Failed to Book Appointment");
				}
				
				
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
		}
	}
}

public static boolean checkdoctoravailablility(int doctorid,String appointmentdate,Connection connection)
{
	try
	{
	String query="SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_date=?";
	
	PreparedStatement p =connection.prepareStatement(query);
	p.setInt(1,  doctorid);
	p.setString(2,  appointmentdate);
	ResultSet r=p.executeQuery();
	if(r.next())
	{
		int count=r.getInt(1);
		if(count==0)
			return true;
		else
			return false;
	}
	}
	catch(Exception e)
	{
		
	}
	return false;
}

}
