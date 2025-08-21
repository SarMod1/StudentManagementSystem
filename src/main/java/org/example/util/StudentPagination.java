package org.example.util;
import org.example.model.StudentEntity;

import java.util.List;
import java.util.Scanner;

public class StudentPagination {
    public static void listStudentsPaginated(List<StudentEntity> students, int pageSize){
        Scanner scanner = new Scanner(System.in);

        int totalPages = (int) Math.ceil((double) students.size() / pageSize);
        int currentPage = 1;

        while(true){
            System.out.println("\nPagina " + currentPage + " / " + totalPages);

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, students.size());

            for(int i = start; i < end; i++){
                System.out.println(students.get(i));
            }

            System.out.println("\n[N]ext, [P]revious, [E]xit?");
            String choice = scanner.nextLine().trim().toLowerCase();

            if(choice.equals("n") && currentPage < totalPages){
                currentPage++;
            } else if (choice.equals("p") && currentPage > 1){
                currentPage--;
            } else if(choice.equals("e")){
                break;
            }
        }
    }
}
