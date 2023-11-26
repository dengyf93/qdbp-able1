/*
 * Copyright 2002-2021 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.gitee.qdbp.able.jdbc.utils;

import java.io.File;
import java.io.IOException;
import java.io.LineNumberReader;
import java.io.Reader;
import java.io.StringReader;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.enums.FileErrorCode;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.i18n.LocaleTools;
import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.files.FileTools;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.ClassTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;


/**
 * copy from spring-jdbc-5.3.23.jar ScriptUtils<br>
 * Generic utility methods for working with SQL scripts in conjunction with JDBC.
 *
 * <p>Mainly for internal use within the framework.</p>
 *
 * @author Thomas Risberg
 * @author Sam Brannen
 * @author Juergen Hoeller
 * @author Keith Donald
 * @author Dave Syer
 * @author Chris Beams
 * @author Oliver Gierke
 * @author Chris Baldwin
 * @author Nicolas Debeissat
 * @author Phillip Webb
 */
public abstract class SqlScriptTools {

    private static Logger log;

    static {
        if (ClassTools.isPresent("org.slf4j.Logger")) {
            log = LoggerFactory.getLogger(SqlScriptTools.class);
        }
    }

    /**
     * Default statement separator within SQL scripts: {@code ";"}.
     */
    public static final String DEFAULT_STATEMENT_SEPARATOR = ";";

    /**
     * Fallback statement separator within SQL scripts: {@code "\n"}.
     * <p>Used if neither a custom separator nor the
     * {@link #DEFAULT_STATEMENT_SEPARATOR} is present in a given script.
     */
    public static final String FALLBACK_STATEMENT_SEPARATOR = "\n";

    /**
     * End of file (EOF) SQL statement separator: {@code "^^^ END OF SCRIPT ^^^"}.
     * <p>This value may be supplied as the {@code separator} to {@link
     * #executeSqlScript(Connection, String, String, boolean, boolean, String, String, String, String)}
     * to denote that an SQL script contains a single statement (potentially
     * spanning multiple lines) with no explicit statement separator. Note that
     * such a script should not actually contain this value; it is merely a
     * <em>virtual</em> statement separator.
     */
    public static final String EOF_STATEMENT_SEPARATOR = "^^^ END OF SCRIPT ^^^";

    /**
     * Default prefix for single-line comments within SQL scripts: {@code "--"}.
     */
    public static final String DEFAULT_COMMENT_PREFIX = "--";

    /**
     * Default prefixes for single-line comments within SQL scripts: {@code ["--"]}.
     * @since 5.2
     */
    public static final String[] DEFAULT_COMMENT_PREFIXES = {DEFAULT_COMMENT_PREFIX};

    /**
     * Default start delimiter for block comments within SQL scripts: {@code "/*"}.
     */
    public static final String DEFAULT_BLOCK_COMMENT_START_DELIMITER = "/*";

    /**
     * Default end delimiter for block comments within SQL scripts: <code>"*&#47;"</code>.
     */
    public static final String DEFAULT_BLOCK_COMMENT_END_DELIMITER = "*/";

    /**
     * Execute the given SQL script using default settings for statement
     * separators, comment delimiters, and exception handling flags.
     * <p>Statement separators and comments will be removed before executing
     * individual statements within the supplied script.
     * <p><strong>Warning</strong>: this method does <em>not</em> release the
     * provided {@link Connection}.
     * @param connection the JDBC connection to use to execute the script; already
     * configured and ready to use
     * @param resource resource content script
     * @return all script fragments executed successfully will return true
     * @throws ServiceException if an error occurred while executing the SQL script
     * @see #executeSqlScript(Connection, String, String, boolean, boolean, String, String, String, String)
     * @see #DEFAULT_STATEMENT_SEPARATOR
     * @see #DEFAULT_COMMENT_PREFIX
     * @see #DEFAULT_BLOCK_COMMENT_START_DELIMITER
     * @see #DEFAULT_BLOCK_COMMENT_END_DELIMITER
     */
    public static boolean executeSqlScript(Connection connection, URL resource) {
        return executeSqlScript(connection, resource, false, false);
    }

    /**
     * Execute the given SQL script using default settings for statement
     * separators, comment delimiters, and exception handling flags.
     * <p>Statement separators and comments will be removed before executing
     * individual statements within the supplied script.
     * <p><strong>Warning</strong>: this method does <em>not</em> release the
     * provided {@link Connection}.
     * @param connection the JDBC connection to use to execute the script; already
     * configured and ready to use
     * @param resource resource content script
     * @param continueOnError whether to continue without throwing an exception
     * in the event of an error
     * @param ignoreFailedDrops whether to continue in the event of specifically
     * an error on a {@code DROP} statement
     * @return all script fragments executed successfully will return true
     * @throws ServiceException if an error occurred while executing the SQL script
     * @see #executeSqlScript(Connection, String, String, boolean, boolean, String, String, String, String)
     * @see #DEFAULT_STATEMENT_SEPARATOR
     * @see #DEFAULT_COMMENT_PREFIX
     * @see #DEFAULT_BLOCK_COMMENT_START_DELIMITER
     * @see #DEFAULT_BLOCK_COMMENT_END_DELIMITER
     */
    public static boolean executeSqlScript(Connection connection, URL resource,
            boolean continueOnError, boolean ignoreFailedDrops) {
        String resourceName = PathTools.getFileName(resource.getPath());
        String resourceScript;
        try {
            resourceScript = PathTools.downloadString(resource);
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR).setDetails(resource.toString());
        }
        return executeSqlScript(connection, resourceName, resourceScript, continueOnError, ignoreFailedDrops,
                DEFAULT_COMMENT_PREFIX, DEFAULT_STATEMENT_SEPARATOR,
                DEFAULT_BLOCK_COMMENT_START_DELIMITER, DEFAULT_BLOCK_COMMENT_END_DELIMITER);
    }

    /**
     * Execute the given SQL script using default settings for statement
     * separators, comment delimiters, and exception handling flags.
     * <p>Statement separators and comments will be removed before executing
     * individual statements within the supplied script.
     * <p><strong>Warning</strong>: this method does <em>not</em> release the
     * provided {@link Connection}.
     * @param connection the JDBC connection to use to execute the script; already
     * configured and ready to use
     * @param resource resource content script
     * @return all script fragments executed successfully will return true
     * @throws ServiceException if an error occurred while executing the SQL script
     * @see #executeSqlScript(Connection, String, String, boolean, boolean, String, String, String, String)
     * @see #DEFAULT_STATEMENT_SEPARATOR
     * @see #DEFAULT_COMMENT_PREFIX
     * @see #DEFAULT_BLOCK_COMMENT_START_DELIMITER
     * @see #DEFAULT_BLOCK_COMMENT_END_DELIMITER
     */
    public static boolean executeSqlScript(Connection connection, File resource) {
        return executeSqlScript(connection, resource, false, false);
    }

    /**
     * Execute the given SQL script using default settings for statement
     * separators, comment delimiters, and exception handling flags.
     * <p>Statement separators and comments will be removed before executing
     * individual statements within the supplied script.
     * <p><strong>Warning</strong>: this method does <em>not</em> release the
     * provided {@link Connection}.
     * @param connection the JDBC connection to use to execute the script; already
     * configured and ready to use
     * @param resource resource content script
     * @param continueOnError whether to continue without throwing an exception
     * in the event of an error
     * @param ignoreFailedDrops whether to continue in the event of specifically
     * an error on a {@code DROP} statement
     * @return all script fragments executed successfully will return true
     * @throws ServiceException if an error occurred while executing the SQL script
     * @see #executeSqlScript(Connection, String, String, boolean, boolean, String, String, String, String)
     * @see #DEFAULT_STATEMENT_SEPARATOR
     * @see #DEFAULT_COMMENT_PREFIX
     * @see #DEFAULT_BLOCK_COMMENT_START_DELIMITER
     * @see #DEFAULT_BLOCK_COMMENT_END_DELIMITER
     */
    public static boolean executeSqlScript(Connection connection, File resource,
            boolean continueOnError, boolean ignoreFailedDrops) {
        String resourceName = resource.getName();
        String resourceScript;
        try {
            resourceScript = FileTools.readTextContent(resource);
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR).setDetails(resource.toString());
        }
        return executeSqlScript(connection, resourceName, resourceScript, continueOnError, ignoreFailedDrops,
                DEFAULT_COMMENT_PREFIX, DEFAULT_STATEMENT_SEPARATOR,
                DEFAULT_BLOCK_COMMENT_START_DELIMITER, DEFAULT_BLOCK_COMMENT_END_DELIMITER);
    }

    /**
     * Execute the given SQL script using default settings for statement
     * separators, comment delimiters, and exception handling flags.
     * <p>Statement separators and comments will be removed before executing
     * individual statements within the supplied script.
     * <p><strong>Warning</strong>: this method does <em>not</em> release the
     * provided {@link Connection}.
     * @param connection the JDBC connection to use to execute the script; already
     * configured and ready to use
     * @param resourceName resource name
     * @param resourceScript resource content script
     * @return all script fragments executed successfully will return true
     * @throws ServiceException if an error occurred while executing the SQL script
     * @see #executeSqlScript(Connection, String, String, boolean, boolean, String, String, String, String)
     * @see #DEFAULT_STATEMENT_SEPARATOR
     * @see #DEFAULT_COMMENT_PREFIX
     * @see #DEFAULT_BLOCK_COMMENT_START_DELIMITER
     * @see #DEFAULT_BLOCK_COMMENT_END_DELIMITER
     */
    public static boolean executeSqlScript(Connection connection, String resourceName, String resourceScript) {
        return executeSqlScript(connection, resourceName, resourceScript, false, false,
                DEFAULT_COMMENT_PREFIX, DEFAULT_STATEMENT_SEPARATOR,
                DEFAULT_BLOCK_COMMENT_START_DELIMITER, DEFAULT_BLOCK_COMMENT_END_DELIMITER);
    }

    /**
     * Execute the given SQL script using default settings for statement
     * separators, comment delimiters, and exception handling flags.
     * <p>Statement separators and comments will be removed before executing
     * individual statements within the supplied script.
     * <p><strong>Warning</strong>: this method does <em>not</em> release the
     * provided {@link Connection}.
     * @param connection the JDBC connection to use to execute the script; already
     * configured and ready to use
     * @param resourceName resource name
     * @param resourceScript resource content script
     * @param continueOnError whether to continue without throwing an exception
     * in the event of an error
     * @param ignoreFailedDrops whether to continue in the event of specifically
     * an error on a {@code DROP} statement
     * @return all script fragments executed successfully will return true
     * @throws ServiceException if an error occurred while executing the SQL script
     * @see #executeSqlScript(Connection, String, String, boolean, boolean, String, String, String, String)
     * @see #DEFAULT_STATEMENT_SEPARATOR
     * @see #DEFAULT_COMMENT_PREFIX
     * @see #DEFAULT_BLOCK_COMMENT_START_DELIMITER
     * @see #DEFAULT_BLOCK_COMMENT_END_DELIMITER
     */
    public static boolean executeSqlScript(Connection connection, String resourceName, String resourceScript,
            boolean continueOnError, boolean ignoreFailedDrops) {
        return executeSqlScript(connection, resourceName, resourceScript, continueOnError, ignoreFailedDrops,
                DEFAULT_COMMENT_PREFIX, DEFAULT_STATEMENT_SEPARATOR,
                DEFAULT_BLOCK_COMMENT_START_DELIMITER, DEFAULT_BLOCK_COMMENT_END_DELIMITER);
    }

    /**
     * Execute the given SQL script.
     * <p>Statement separators and comments will be removed before executing
     * individual statements within the supplied script.
     * <p><strong>Warning</strong>: this method does <em>not</em> release the
     * provided {@link Connection}.
     * @param connection the JDBC connection to use to execute the script; already
     * configured and ready to use
     * @param resourceName resource name
     * @param resourceScript resource content script
     * @param continueOnError whether to continue without throwing an exception
     * in the event of an error
     * @param ignoreFailedDrops whether to continue in the event of specifically
     * an error on a {@code DROP} statement
     * @param commentPrefix the prefix that identifies single-line comments in the
     * SQL script (typically "--")
     * @param separator the script statement separator; defaults to
     * {@value #DEFAULT_STATEMENT_SEPARATOR} if not specified and falls back to
     * {@value #FALLBACK_STATEMENT_SEPARATOR} as a last resort; may be set to
     * {@value #EOF_STATEMENT_SEPARATOR} to signal that the script contains a
     * single statement without a separator
     * @param blockCommentStartDelimiter the <em>start</em> block comment delimiter
     * @param blockCommentEndDelimiter the <em>end</em> block comment delimiter
     * @return all script fragments executed successfully will return true
     * @throws ServiceException if an error occurred while executing the SQL script
     * @see #DEFAULT_STATEMENT_SEPARATOR
     * @see #FALLBACK_STATEMENT_SEPARATOR
     * @see #EOF_STATEMENT_SEPARATOR
     */
    public static boolean executeSqlScript(Connection connection, String resourceName, String resourceScript,
            boolean continueOnError, boolean ignoreFailedDrops, String commentPrefix, String separator,
            String blockCommentStartDelimiter, String blockCommentEndDelimiter) {
        return executeSqlScript(connection, resourceName, resourceScript, continueOnError, ignoreFailedDrops,
                new String[] { commentPrefix }, separator, blockCommentStartDelimiter, blockCommentEndDelimiter);
    }

    /**
     * Execute the given SQL script.
     * <p>Statement separators and comments will be removed before executing
     * individual statements within the supplied script.
     * <p><strong>Warning</strong>: this method does <em>not</em> release the
     * provided {@link Connection}.
     * @param connection the JDBC connection to use to execute the script; already
     * configured and ready to use
     * @param resourceName resource name
     * @param resourceScript resource content script
     * @param continueOnError whether to continue without throwing an exception
     * in the event of an error
     * @param ignoreFailedDrops whether to continue in the event of specifically
     * an error on a {@code DROP} statement
     * @param commentPrefixes the prefixes that identify single-line comments in the
     * SQL script (typically "--")
     * @param separator the script statement separator; defaults to
     * {@value #DEFAULT_STATEMENT_SEPARATOR} if not specified and falls back to
     * {@value #FALLBACK_STATEMENT_SEPARATOR} as a last resort; may be set to
     * {@value #EOF_STATEMENT_SEPARATOR} to signal that the script contains a
     * single statement without a separator
     * @param blockCommentStartDelimiter the <em>start</em> block comment delimiter
     * @param blockCommentEndDelimiter the <em>end</em> block comment delimiter
     * @return all script fragments executed successfully will return true
     * @throws ServiceException if an error occurred while executing the SQL script
     * @since 5.2
     * @see #DEFAULT_STATEMENT_SEPARATOR
     * @see #FALLBACK_STATEMENT_SEPARATOR
     * @see #EOF_STATEMENT_SEPARATOR
     */
    public static boolean executeSqlScript(Connection connection, String resourceName, String resourceScript,
            boolean continueOnError, boolean ignoreFailedDrops, String[] commentPrefixes, String separator,
            String blockCommentStartDelimiter, String blockCommentEndDelimiter) {
        try {
            if (log != null && log.isDebugEnabled()) {
                log.debug("Executing SQL script from " + resourceName);
            }
            long startTime = System.currentTimeMillis();

            // clear comment
            String script;
            try {
                script = readScript(resourceScript, separator, commentPrefixes, blockCommentEndDelimiter);
            } catch (IOException e) {
                throw new ServiceException(ScriptErrorCode.SCRIPT_READ_ERROR)
                        .setDetails("Cannot read SQL script from " + resourceName);
            }

            if (separator == null) {
                separator = DEFAULT_STATEMENT_SEPARATOR;
            }
            if (!EOF_STATEMENT_SEPARATOR.equals(separator) &&
                    !containsStatementSeparator(resourceName, script, separator, commentPrefixes,
                        blockCommentStartDelimiter, blockCommentEndDelimiter)) {
                separator = FALLBACK_STATEMENT_SEPARATOR;
            }

            List<String> statements = new ArrayList<>();
            splitSqlScript(resourceName, script, separator, commentPrefixes, blockCommentStartDelimiter,
                    blockCommentEndDelimiter, statements);

            int stmtNumber = 0;
            boolean allSuccessfully = true;
            Statement stmt = connection.createStatement();
            try {
                for (String statement : statements) {
                    stmtNumber++;
                    try {
                        stmt.execute(statement);
                        int rowsAffected = stmt.getUpdateCount();
                        if (log != null && log.isDebugEnabled()) {
                            String ellipsis = ellipsisScript(statement, 100);
                            log.debug(rowsAffected + " returned as update count for SQL[{}]: {}", stmtNumber, ellipsis);
                            SQLWarning warning = stmt.getWarnings();
                            while (warning != null) {
                                log.debug("SQLWarning ignored: SQL state '{}', error code '{}', message [{}]",
                                        warning.getSQLState(), warning.getErrorCode(), warning.getMessage());
                                warning = warning.getNextWarning();
                            }
                        }
                    } catch (SQLException e) {
                        boolean dropStatement = startsWithIgnoreCase(statement.trim(), "drop");
                        if (!dropStatement || !ignoreFailedDrops) {
                            allSuccessfully = false;
                        }
                        if (continueOnError || (dropStatement && ignoreFailedDrops)) {
                            if (log != null && log.isDebugEnabled()) {
                                String ellipsis = ellipsisScript(statement, 100);
                                String message = buildExecuteMessage(ellipsis, stmtNumber, resourceName);
                                log.debug(message, e);
                            }
                        } else {
                            String ellipsis = ellipsisScript(statement, 100);
                            throw buildExecuteException(ellipsis, stmtNumber, resourceName, e);
                        }
                    }
                }
            } finally {
                try {
                    stmt.close();
                } catch (Throwable e) {
                    if (log != null && log.isTraceEnabled()) {
                        log.trace("Could not close JDBC Statement", e);
                    }
                }
            }

            long elapsedTime = System.currentTimeMillis() - startTime;
            if (log != null && log.isDebugEnabled()) {
                log.debug("Executed {} SQL script statement from {} in {} ms.", stmtNumber, resourceName, elapsedTime);
            }
            return allSuccessfully;
        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            }
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e)
                    .setDetails("Failed to execute database script from resource [{}]", resourceName);
        }
    }

    /**
     * Read a script from the provided resource, using the supplied comment prefixes
     * and statement separator, and build a {@code String} containing the lines.
     * <p>Lines <em>beginning</em> with one of the comment prefixes are excluded
     * from the results; however, line comments anywhere else &mdash; for example,
     * within a statement &mdash; will be included in the results.
     * @param resource the script string
     * to be processed
     * @param separator the statement separator in the SQL script (typically ";")
     * @param commentPrefixes the prefixes that identify comments in the SQL script
     * (typically "--")
     * @param blockCommentEndDelimiter the <em>end</em> block comment delimiter
     * @return a {@code String} containing the script lines
     * @throws IOException in case of I/O errors
     */
    static String readScript(String resource, String separator,
            String[] commentPrefixes, String blockCommentEndDelimiter) throws IOException {

        Reader reader = new StringReader(resource);
        try (LineNumberReader lnr = new LineNumberReader(reader)) {
            return readScript(lnr, commentPrefixes, separator, blockCommentEndDelimiter);
        }
    }

    /**
     * Read a script from the provided {@code LineNumberReader}, using the supplied
     * comment prefixes and statement separator, and build a {@code String} containing
     * the lines.
     * <p>Lines <em>beginning</em> with one of the comment prefixes are excluded
     * from the results; however, line comments anywhere else &mdash; for example,
     * within a statement &mdash; will be included in the results.
     * @param lineNumberReader the {@code LineNumberReader} containing the script
     * to be processed
     * @param commentPrefixes the prefixes that identify comments in the SQL script
     * (typically "--")
     * @param separator the statement separator in the SQL script (typically ";")
     * @param blockCommentEndDelimiter the <em>end</em> block comment delimiter
     * @return a {@code String} containing the script lines
     * @throws IOException in case of I/O errors
     * @since 5.2
     */
    private static String readScript(LineNumberReader lineNumberReader, String[] commentPrefixes,
            String separator, String blockCommentEndDelimiter) throws IOException {

        String currentStatement = lineNumberReader.readLine();
        StringBuilder scriptBuilder = new StringBuilder();
        while (currentStatement != null) {
            if ((blockCommentEndDelimiter != null && currentStatement.contains(blockCommentEndDelimiter)) ||
                (commentPrefixes != null && !startsWithAny(currentStatement, commentPrefixes, 0))) {
                if (scriptBuilder.length() > 0) {
                    scriptBuilder.append('\n');
                }
                scriptBuilder.append(currentStatement);
            }
            currentStatement = lineNumberReader.readLine();
        }
        appendSeparatorToScriptIfNecessary(scriptBuilder, separator);
        return scriptBuilder.toString();
    }

    private static void appendSeparatorToScriptIfNecessary(StringBuilder scriptBuilder, String separator) {
        if (separator == null) {
            return;
        }
        String trimmed = separator.trim();
        if (trimmed.length() == separator.length()) {
            return;
        }
        // separator ends in whitespace, so we might want to see if the script is trying
        // to end the same way
        if (scriptBuilder.lastIndexOf(trimmed) == scriptBuilder.length() - trimmed.length()) {
            scriptBuilder.append(separator.substring(trimmed.length()));
        }
    }

    /**
     * Determine if the provided SQL script contains the specified statement separator.
     * <p>This method is intended to be used to find the string separating each
     * SQL statement &mdash; for example, a ';' character.
     * <p>Any occurrence of the separator within the script will be ignored if it
     * is within a <em>literal</em> block of text enclosed in single quotes
     * ({@code '}) or double quotes ({@code "}), if it is escaped with a backslash
     * ({@code \}), or if it is within a single-line comment or block comment.
     * @param resource the resource from which the script was read, or {@code null}
     * if unknown
     * @param script the SQL script to search within
     * @param separator the statement separator to search for
     * @param commentPrefixes the prefixes that identify single-line comments
     * (typically {@code "--"})
     * @param blockCommentStartDelimiter the <em>start</em> block comment delimiter
     * (typically {@code "/*"})
     * @param blockCommentEndDelimiter the <em>end</em> block comment delimiter
     * (typically <code>"*&#47;"</code>)
     * @since 5.2.16
     */
    private static boolean containsStatementSeparator(String resource, String script,
            String separator, String[] commentPrefixes, String blockCommentStartDelimiter,
            String blockCommentEndDelimiter) {

        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inEscape = false;

        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);
            if (inEscape) {
                inEscape = false;
                continue;
            }
            // MySQL style escapes
            if (c == '\\') {
                inEscape = true;
                continue;
            }
            if (!inDoubleQuote && (c == '\'')) {
                inSingleQuote = !inSingleQuote;
            }
            else if (!inSingleQuote && (c == '"')) {
                inDoubleQuote = !inDoubleQuote;
            }
            if (!inSingleQuote && !inDoubleQuote) {
                if (script.startsWith(separator, i)) {
                    return true;
                }
                else if (startsWithAny(script, commentPrefixes, i)) {
                    // Skip over any content from the start of the comment to the EOL
                    int indexOfNextNewline = script.indexOf('\n', i);
                    if (indexOfNextNewline > i) {
                        i = indexOfNextNewline;
                        continue;
                    }
                    else {
                        // If there's no EOL, we must be at the end of the script, so stop here.
                        break;
                    }
                }
                else if (script.startsWith(blockCommentStartDelimiter, i)) {
                    // Skip over any block comments
                    int indexOfCommentEnd = script.indexOf(blockCommentEndDelimiter, i);
                    if (indexOfCommentEnd > i) {
                        i = indexOfCommentEnd + blockCommentEndDelimiter.length() - 1;
                        continue;
                    }
                    else {
                        String cause = "Missing block comment end delimiter: " + blockCommentEndDelimiter;
                        throw buildParseException(cause, resource);
                    }
                }
            }
        }

        return false;
    }

    private static ServiceException buildParseException(String message, String resource) {
        String details = String.format("Failed to parse SQL script from resource [%s]: %s",
                (resource == null ? "<unknown>" : resource), message);
        return new ServiceException(ScriptErrorCode.SCRIPT_PARSE_ERROR).setDetails(details);
    }

    private static String buildExecuteMessage(String stmt, int stmtNumber, String resource) {
        return String.format("Failed to execute SQL script statement #%s of [%s]: %s",
                stmtNumber, (resource == null ? "<unknown>" : resource), stmt);
    }

    private static ServiceException buildExecuteException(String stmt, int stmtNumber, String resource, Throwable e) {
        String details = buildExecuteMessage(stmt, stmtNumber, resource);
        return new ServiceException(ScriptErrorCode.SCRIPT_EXECUTE_ERROR, e).setDetails(details);
    }

    private static String ellipsisScript(String script, int limit) {
        String inline = StringTools.replace(script, "\r\n", " ", "\r", " ", "\n", " ");
        return StringTools.ellipsis(inline, limit);
    }

    /**
     * Split an SQL script into separate statements delimited by the provided
     * separator string. Each individual statement will be added to the provided
     * {@code List}.
     * <p>Within the script, the provided {@code commentPrefixes} will be honored:
     * any text beginning with one of the comment prefixes and extending to the
     * end of the line will be omitted from the output. Similarly, the provided
     * {@code blockCommentStartDelimiter} and {@code blockCommentEndDelimiter}
     * delimiters will be honored: any text enclosed in a block comment will be
     * omitted from the output. In addition, multiple adjacent whitespace characters
     * will be collapsed into a single space.
     * @param resource the resource from which the script was read
     * @param script the SQL script
     * @param separator text separating each statement
     * (typically a ';' or newline character)
     * @param commentPrefixes the prefixes that identify SQL line comments
     * (typically "--")
     * @param blockCommentStartDelimiter the <em>start</em> block comment delimiter;
     * never {@code null} or empty
     * @param blockCommentEndDelimiter the <em>end</em> block comment delimiter;
     * never {@code null} or empty
     * @param statements the list that will contain the individual statements
     * @throws ServiceException if an error occurred while splitting the SQL script
     * @since 5.2
     */
    private static void splitSqlScript(String resource, String script,
            String separator, String[] commentPrefixes, String blockCommentStartDelimiter,
            String blockCommentEndDelimiter, List<String> statements) {

        VerifyTools.requireNotBlank(script, "script");
        VerifyTools.requireNotBlank(separator, "separator");
        VerifyTools.requireNotBlank(commentPrefixes, "commentPrefixes");
        for (String commentPrefix : commentPrefixes) {
            VerifyTools.requireNotBlank(commentPrefix, "commentPrefixes");
        }
        VerifyTools.requireNotBlank(blockCommentStartDelimiter, "blockCommentStartDelimiter");
        VerifyTools.requireNotBlank(blockCommentEndDelimiter, "blockCommentEndDelimiter");

        StringBuilder sb = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inEscape = false;

        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);
            if (inEscape) {
                inEscape = false;
                sb.append(c);
                continue;
            }
            // MySQL style escapes
            if (c == '\\') {
                inEscape = true;
                sb.append(c);
                continue;
            }
            if (!inDoubleQuote && (c == '\'')) {
                inSingleQuote = !inSingleQuote;
            } else if (!inSingleQuote && (c == '"')) {
                inDoubleQuote = !inDoubleQuote;
            }
            if (!inSingleQuote && !inDoubleQuote) {
                if (script.startsWith(separator, i)) {
                    // We've reached the end of the current statement
                    if (sb.length() > 0) {
                        statements.add(sb.toString());
                        sb = new StringBuilder();
                    }
                    i += separator.length() - 1;
                    continue;
                } else if (startsWithAny(script, commentPrefixes, i)) {
                    // Skip over any content from the start of the comment to the EOL
                    int indexOfNextNewline = script.indexOf('\n', i);
                    if (indexOfNextNewline > i) {
                        i = indexOfNextNewline;
                        continue;
                    } else {
                        // If there's no EOL, we must be at the end of the script, so stop here.
                        break;
                    }
                } else if (script.startsWith(blockCommentStartDelimiter, i)) {
                    // Skip over any block comments
                    int indexOfCommentEnd = script.indexOf(blockCommentEndDelimiter, i);
                    if (indexOfCommentEnd > i) {
                        i = indexOfCommentEnd + blockCommentEndDelimiter.length() - 1;
                        continue;
                    } else {
                        String cause = "Missing block comment end delimiter: " + blockCommentEndDelimiter;
                        throw buildParseException(cause, resource);
                    }
                } else if (c == ' ' || c == '\r' || c == '\n' || c == '\t') {
                    // Avoid multiple adjacent whitespace characters
                    if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ') {
                        c = ' ';
                    } else {
                        continue;
                    }
                }
            }
            sb.append(c);
        }

        if (sb.length() > 0) {
            statements.add(sb.toString());
        }
    }

    private static boolean startsWithAny(String script, String[] prefixes, int offset) {
        for (String prefix : prefixes) {
            if (script.startsWith(prefix, offset)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Test if the given {@code String} starts with the specified prefix,
     * ignoring upper/lower case.
     * @param str the {@code String} to check
     * @param prefix the prefix to look for
     * @see String#startsWith
     */
    private static boolean startsWithIgnoreCase(String str, String prefix) {
        return (str != null && prefix != null && str.length() >= prefix.length() &&
                str.regionMatches(true, 0, prefix, 0, prefix.length()));
    }


    /**
     * 脚本错误枚举
     *
     * @author zhaohuihua
     * @version 20211127
     */
    private enum ScriptErrorCode implements IResultMessage {

        /** 脚本读取异常 **/
        SCRIPT_READ_ERROR,
        /** 脚本解析异常 **/
        SCRIPT_PARSE_ERROR,
        /** 脚本执行失败 **/
        SCRIPT_EXECUTE_ERROR;

        /** {@inheritDoc} **/
        @Override
        public String getCode() {
            return this.name();
        }

        /** {@inheritDoc} **/
        @Override
        public String getMessage() {
            return LocaleTools.getMessage(this);
        }
    }
}
