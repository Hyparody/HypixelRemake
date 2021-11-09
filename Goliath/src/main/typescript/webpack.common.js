const path = require('path');
const webpack = require('webpack')

module.exports = {
    entry: {
        "io": './src/io.tsx',
        "home": './src/home.tsx',
        "chart": './src/chart.tsx'
    },
    module: {
        rules: [
            {
                test: /\.less$/,
                use: [
                    "style-loader",
                    {
                        loader: "@teamsupercell/typings-for-css-modules-loader",
                    },
                    {
                        loader: "css-loader",
                        options: {
                            modules: true
                        }
                    },
                    "less-loader"
                ]
            },
            {
                test: /\.tsx?$/,
                use: 'ts-loader',
                exclude: /node_modules/,
            },
            {
                test: /\.css$/,
                use: [
                    "style-loader",
                    "css-loader"
                ]
            }
        ],
    },
    resolve: {
        extensions: ['.less', '.css', '.tsx', '.ts', '.js'],
    },
    output: {
        path: path.resolve(__dirname, "../web/js"),
        filename: "[name].js",
    },
    optimization: {
        runtimeChunk: {
            name: 'commons'
        },
        splitChunks: {
            chunks: 'async',
            minSize: 20000,
            minRemainingSize: 0,
            minChunks: 1,
            maxAsyncRequests: 30,
            maxInitialRequests: 30,
            enforceSizeThreshold: 50000,
            cacheGroups: {
                commons: {
                    name: 'commons',
                    chunks: 'initial',
                    minChunks: 2,
                },
                // defaultVendz
            },
        },
    },
    plugins: []
};