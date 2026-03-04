package com.the_tms.utils;

import android.app.backup.BackupAgentHelper;
import android.app.backup.FileBackupHelper;

/**
 * Created by Amlan on 11/9/2017.
 */

 public class BackupHelper extends BackupAgentHelper
{

        // The name of the SharedPreferences file
        //static final String HIGH_SCORES_FILENAME = "com.the_tms_preferences";

        static final String File_Name_Of_Prefrences = "com.the_tms_preferences";

        // A key to uniquely identify the set of backup data
        static final String FILES_BACKUP_KEY = "AEdPqrEAAAAIj7nvw8oAXLSTBcOU_JefG11-r0KkD8fOoT7Sjw";

        // Allocate a helper and add it to the backup agent
        @Override
        public void onCreate()
        {
            FileBackupHelper helper = new FileBackupHelper(this, File_Name_Of_Prefrences);
            addHelper(FILES_BACKUP_KEY, helper);
        }


}
